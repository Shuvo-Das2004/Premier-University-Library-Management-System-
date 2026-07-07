<#
Usage: Run this script from the project root in PowerShell:

    .\push-to-github.ps1 -RemoteUrl "https://github.com/owner/repo.git" -CommitMessage "Initial commit"

It will initialize a git repo if necessary, create a commit, add the remote, and push the `main` branch.
You will be prompted to authenticate by Git (enter your GitHub username and PAT/password when asked).
#>
param(
    [string]$RemoteUrl = "https://github.com/Shuvo-Das2004/Premier-University-Library-Management-System-.git",
    [string]$CommitMessage = "Initial commit"
)

function Check-Git {
    if (-not (Get-Command git -ErrorAction SilentlyContinue)) {
        Write-Error "Git is not installed or not on PATH. Install Git and retry."
        exit 1
    }
}

Check-Git

# Ensure we're in the script folder (user should run script from project root)
$cwd = Get-Location
Write-Host "Working directory: $cwd"

# Optional: ensure global config exists
if (-not (git config --global user.name)) {
    Write-Host "Git user.name is not configured."
    $name = Read-Host "Enter your name for git commits (or press Enter to skip)"
    if ($name) { git config --global user.name "$name" }
}
if (-not (git config --global user.email)) {
    Write-Host "Git user.email is not configured."
    $email = Read-Host "Enter your email for git commits (or press Enter to skip)"
    if ($email) { git config --global user.email "$email" }
}

if (-not (Test-Path .git)) {
    Write-Host "Initializing git repository..."
    git init
} else {
    Write-Host ".git already exists — using existing repository"
}

Write-Host "Adding files and creating commit..."
git add .
try {
    git commit -m "$CommitMessage"
} catch {
    Write-Host "No changes to commit or commit failed: $_"
}

# Remove existing origin to avoid duplicate
try { git remote remove origin 2>$null } catch {}

Write-Host "Adding remote: $RemoteUrl"
git remote add origin $RemoteUrl

Write-Host "Pushing to origin/main (you may be prompted to authenticate)..."
try {
    git branch -M main
    git push -u origin main
    Write-Host "Push complete."
} catch {
    Write-Error "Push failed: $_"
    Write-Host "If authentication fails, create a GitHub Personal Access Token (PAT) and use it as the password when prompted."
}
