# Render UML (PowerShell helper)
# Usage: Open PowerShell in the project folder and run: .\render-uml.ps1

if (-not (Get-Command mmdc -ErrorAction SilentlyContinue)) {
    Write-Host "mermaid-cli (mmdc) not found. Installing..." -ForegroundColor Yellow
    npm install -g @mermaid-js/mermaid-cli
}

Write-Host "Rendering UML.mmd -> UML.svg" -ForegroundColor Green
mmdc -i UML.mmd -o UML.svg

Write-Host "Rendering UML.mmd -> UML.png (1600px width)" -ForegroundColor Green
mmdc -i UML.mmd -o UML.png -w 1600

Write-Host "Done. Files: UML.svg, UML.png" -ForegroundColor Cyan
