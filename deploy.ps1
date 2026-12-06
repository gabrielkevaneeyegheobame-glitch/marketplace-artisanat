# =====================================================================
# deploy.ps1 - Deploie marketplace-artisanat sur GitHub puis Render
# A lancer DANS le dossier du projet (celui qui contient pom.xml).
#   powershell -ExecutionPolicy Bypass -File .\deploy.ps1
#
# Prerequis (a faire a la main une seule fois) :
#   1. Git installe          : https://git-scm.com
#   2. GitHub CLI installe   : https://cli.github.com   puis   gh auth login
#   3. Compte TiDB Cloud + cluster Starter cree (hote, utilisateur, mot de passe)
#   4. Compte Render + cle API (Account Settings > API Keys)
# =====================================================================

# "Continue" : sous PowerShell 5.1, "Stop" fait planter le script des qu'une commande
# externe (git, gh) ecrit un avertissement. Les erreurs sont verifiees a la main.
$ErrorActionPreference = "Continue"

function Fail($msg) { Write-Host "ERREUR : $msg" -ForegroundColor Red; exit 1 }
function Step($msg) { Write-Host "`n==> $msg" -ForegroundColor Cyan }

# ---------- 0. Verifications ----------
Step "Verification des outils"
if (-not (Test-Path ".\pom.xml"))     { Fail "Lancez ce script dans le dossier du projet (pom.xml introuvable)." }
if (-not (Test-Path ".\Dockerfile"))  { Fail "Dockerfile introuvable. Utilisez le zip marketplace-artisanat-deploy." }
if (-not (Get-Command git -ErrorAction SilentlyContinue)) { Fail "Git n'est pas installe (https://git-scm.com)." }
if (-not (Get-Command gh  -ErrorAction SilentlyContinue)) { Fail "GitHub CLI n'est pas installe (https://cli.github.com)." }
gh auth status *> $null
if ($LASTEXITCODE -ne 0) { Fail "Connectez-vous d'abord a GitHub avec : gh auth login" }

# ---------- 1. Questions ----------
Step "Informations necessaires"
$repoName = Read-Host "Nom du depot GitHub a creer [marketplace-artisanat]"
if ([string]::IsNullOrWhiteSpace($repoName)) { $repoName = "marketplace-artisanat" }

$dbHost = Read-Host "Hote TiDB (ex: gateway01.xxx.tidbcloud.com)"
$dbPort = Read-Host "Port TiDB [4000]"
if ([string]::IsNullOrWhiteSpace($dbPort)) { $dbPort = "4000" }
$dbUser = Read-Host "Utilisateur TiDB (ex: xxxx.root)"
$dbPassSecure = Read-Host "Mot de passe TiDB" -AsSecureString
$dbPass = [System.Net.NetworkCredential]::new("", $dbPassSecure).Password
$renderKeySecure = Read-Host "Cle API Render" -AsSecureString
$renderKey = [System.Net.NetworkCredential]::new("", $renderKeySecure).Password

if (-not $dbHost -or -not $dbUser -or -not $dbPass -or -not $renderKey) { Fail "Toutes les informations sont obligatoires." }

$dbUrl = "jdbc:mysql://${dbHost}:${dbPort}/marketplace_artisanat?createDatabaseIfNotExist=true&sslMode=VERIFY_IDENTITY&serverTimezone=UTC&useUnicode=true&characterEncoding=UTF-8"

# ---------- 2. GitHub ----------
Step "Envoi du projet sur GitHub (depot public, sans mot de passe dedans)"
$ghUser = (gh api user --jq .login).Trim()
if (-not $ghUser) { Fail "Impossible de lire votre compte GitHub. Relancez : gh auth login" }
$repoUrl = "https://github.com/$ghUser/$repoName"

if (-not (Test-Path ".\.git")) { git init *> $null }
git config core.safecrlf false
if (-not (git config user.name))  { git config user.name  $ghUser }
if (-not (git config user.email)) { git config user.email "$ghUser@users.noreply.github.com" }

git add . *> $null
git commit -m "Deploiement marketplace-artisanat" *> $null
git rev-parse --verify HEAD *> $null
if ($LASTEXITCODE -ne 0) { Fail "Le commit Git a echoue." }
git branch -M main *> $null

git remote remove origin *> $null
gh repo view "$ghUser/$repoName" *> $null
if ($LASTEXITCODE -ne 0) {
    gh repo create $repoName --public --source . --remote origin --push
    if ($LASTEXITCODE -ne 0) { Fail "Creation du depot GitHub impossible." }
} else {
    Write-Host "Le depot existe deja, mise a jour du code."
    git remote add origin "$repoUrl.git"
    git push -u origin main --force
    if ($LASTEXITCODE -ne 0) { Fail "git push a echoue." }
}
Write-Host "Depot : $repoUrl" -ForegroundColor Green

# ---------- 3. Render ----------
Step "Creation du service sur Render"
$headers = @{ Authorization = "Bearer $renderKey"; Accept = "application/json"; "Content-Type" = "application/json" }

try {
    $owners = Invoke-RestMethod -Uri "https://api.render.com/v1/owners?limit=20" -Headers $headers -Method Get
} catch { Fail "Cle API Render refusee. Verifiez-la dans Render > Account Settings > API Keys." }
$ownerId = $owners[0].owner.id
if (-not $ownerId) { Fail "Impossible de trouver votre espace Render." }

$body = @{
    type       = "web_service"
    name       = $repoName
    ownerId    = $ownerId
    repo       = $repoUrl
    branch     = "main"
    autoDeploy = "yes"
    envVars    = @(
        @{ key = "DB_URL";      value = $dbUrl  },
        @{ key = "DB_USER";     value = $dbUser },
        @{ key = "DB_PASSWORD"; value = $dbPass }
    )
    serviceDetails = @{
        runtime = "docker"
        plan    = "free"
        region  = "frankfurt"
        envSpecificDetails = @{ dockerfilePath = "./Dockerfile"; dockerContext = "." }
    }
} | ConvertTo-Json -Depth 8

try {
    $svc = Invoke-RestMethod -Uri "https://api.render.com/v1/services" -Headers $headers -Method Post -Body $body
} catch {
    Write-Host $_.Exception.Message -ForegroundColor Yellow
    if ($_.ErrorDetails) { Write-Host $_.ErrorDetails.Message -ForegroundColor Yellow }
    Fail "Render a refuse la creation. Faites cette etape a la main (New > Web Service) : le code est deja sur GitHub."
}

$serviceId = $svc.service.id
$siteUrl   = $svc.service.serviceDetails.url
Write-Host "Service cree : $serviceId" -ForegroundColor Green
Write-Host "Tableau de bord : https://dashboard.render.com/web/$serviceId"

# ---------- 4. Suivi du deploiement ----------
Step "Suivi du deploiement (plusieurs minutes, ne fermez pas la fenetre)"
$deadline = (Get-Date).AddMinutes(25)
$last = ""
while ((Get-Date) -lt $deadline) {
    Start-Sleep -Seconds 20
    try {
        $deploys = Invoke-RestMethod -Uri "https://api.render.com/v1/services/$serviceId/deploys?limit=1" -Headers $headers -Method Get
        $status = $deploys[0].deploy.status
    } catch { continue }
    if ($status -ne $last) { Write-Host "Statut : $status"; $last = $status }
    if ($status -eq "live") {
        Write-Host "`nSite en ligne : $siteUrl" -ForegroundColor Green
        Write-Host "Le premier chargement peut prendre ~1 minute (plan gratuit)."
        exit 0
    }
    if ($status -in @("build_failed", "update_failed", "canceled", "deactivated")) {
        Fail "Le deploiement a echoue ($status). Ouvrez l'onglet Logs sur le tableau de bord Render et envoyez-moi les dernieres lignes."
    }
}
Write-Host "Delai depasse. Verifiez l'avancement ici : https://dashboard.render.com/web/$serviceId" -ForegroundColor Yellow
