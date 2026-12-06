# =====================================================================
# mettre-a-jour.ps1 - Applique la mise a jour des images puis l'envoie sur GitHub.
# Render redeploie ensuite tout seul (compter 5 a 10 minutes).
#
# A lancer DANS le dossier du projet (celui qui contient pom.xml), apres y avoir
# copie mise-a-jour-images.zip :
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

# ---------- 1. Application de la mise a jour (si le zip est present) ----------
if (Test-Path ".\mise-a-jour-images.zip") {
    Step "Application de la mise a jour des images"
    Expand-Archive -Path ".\mise-a-jour-images.zip" -DestinationPath "." -Force
    # Ancienne classe qui servait les images depuis le disque : remplacee par ImageController
    Remove-Item ".\src\main\java\com\inptic\marketplace\config\WebConfig.java" -ErrorAction SilentlyContinue
    Write-Host "Fichiers mis a jour." -ForegroundColor Green
} else {
    Write-Host "Pas de mise-a-jour-images.zip ici : envoi des changements deja presents dans le dossier."
}

# ---------- 2. Envoi sur GitHub ----------
Step "Envoi sur GitHub"
git config core.safecrlf false
git add -A *> $null
git commit -m "Stockage des images en base de donnees" *> $null
git push origin main
if ($LASTEXITCODE -ne 0) { Fail "git push a echoue. Verifiez la connexion avec : gh auth status" }

Write-Host "`nEnvoye. Render redeploie le site automatiquement." -ForegroundColor Green
Write-Host "Suivez l'avancement sur https://dashboard.render.com (onglet Events ou Logs de votre service)."
Write-Host "Quand le statut est Live, ouvrez https://marketplace-artisanat.onrender.com"
