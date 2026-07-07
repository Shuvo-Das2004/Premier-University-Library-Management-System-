Premier University — Library Management System

This workspace contains a simple OOP-based Java desktop application for managing books, students, and issues.

Quick Git setup and push (run locally in the project folder):

1. Configure Git (one-time)

```powershell
git config --global user.name "Your Name"
git config --global user.email "you@example.com"
```

2. Initialize and push to GitHub (replace remote URL with your repo if needed)

```powershell
cd 'e:\oop Library Management System'
# create .gitignore is already present
git init
git add .
git commit -m "Initial commit — UI polish and search improvements"
git remote add origin https://github.com/Shuvo-Das2004/Premier-University-Library-Management-System-.git
git branch -M main
git push -u origin main
```

Authentication notes:
- For HTTPS pushes, create a GitHub Personal Access Token (PAT) and use it when prompted for a password.
- For SSH pushes, set up SSH keys and use the SSH remote URL: `git@github.com:Shuvo-Das2004/Premier-University-Library-Management-System-.git`

Helper script:
- `push-to-github.ps1` (PowerShell) automates the commands above. Run it locally from the project root.

If you want, I can also prepare an SSH setup guide or help create a PAT step-by-step.