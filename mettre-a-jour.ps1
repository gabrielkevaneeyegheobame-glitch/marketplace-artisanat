# =====================================================================
# mettre-a-jour.ps1 - Applique la mise a jour des images puis l'envoie sur GitHub.
# Render redeploie ensuite tout seul (compter 5 a 10 minutes).
#
# A lancer DANS le dossier du projet (celui qui contient pom.xml), apres y avoir
# copie le ou les fichiers mise-a-jour-*.zip :
#   powershell -ExecutionPolicy Bypass -File .\mettre-a-jour.ps1
#
# Ce script peut aussi servir pour toute future modification du code :
# lancez-le sans zip, il enverra simplement vos changements sur GitHub.
# =====================================================================

$ErrorActionPreference = "Continue"

function Fail($msg) { Write-Host "ERREUR : $msg" -ForegroundColor Red; exit 1 }
function Step($msg) { Write-Host "`n==> $msg" -ForegroundColor Cyan }

if (-not (Test-Path ".\pom.xml")) { Fail "Lancez ce script dans le dossier du projet (pom.xml introuvable)." }
if (-not (Test-Path ".\.git"))    { Fail "Ce dossier n'est pas relie a GitHub. Utilisez d'abord deploy.ps1." }
if (-not (Get-Command git -ErrorAction SilentlyContinue)) { Fail "Git n'est pas installe." }

# ---------- 1. Application des mises a jour (tous les fichiers mise-a-jour-*.zip) ----------
$zips = Get-ChildItem -Path "." -Filter "mise-a-jour-*.zip" -File
if ($zips) {
    foreach ($z in $zips) {
        Step "Application de $($z.Name)"
        Expand-Archive -Path $z.FullName -DestinationPath "." -Force
        # Evite de reappliquer le meme zip la prochaine fois
        Rename-Item -Path $z.FullName -NewName ($z.Name + ".appliquee") -Force
    }
    # Ancienne classe qui servait les images depuis le disque : remplacee par ImageController
    Remove-Item ".\src\main\java\com\inptic\marketplace\config\WebConfig.java" -ErrorAction SilentlyContinue
    Write-Host "Fichiers mis a jour." -ForegroundColor Green
} else {
    Write-Host "Aucun fichier mise-a-jour-*.zip ici : envoi des changements deja presents dans le dossier."
}

# ---------- 2. Envoi sur GitHub ----------
Step "Envoi sur GitHub"
git config core.safecrlf false
git add -A *> $null
git commit -m "Mise a jour du projet" *> $null
git push origin main
if ($LASTEXITCODE -ne 0) { Fail "git push a echoue. Verifiez la connexion avec : gh auth status" }

Write-Host "`nEnvoye. Render redeploie le site automatiquement." -ForegroundColor Green
Write-Host "Suivez l'avancement sur https://dashboard.render.com (onglet Events ou Logs de votre service)."
Write-Host "Quand le statut est Live, ouvrez https://marketplace-artisanat.onrender.com"
