# 📝 DevOps Commands Guide: Basic to Advanced

## 🚀 Basic Workflow (For Beginners)

### 1. Create a simple file
```bash
# Create a file using echo
echo "Hello, GitHub!" > hello.txt

# Or use cat << EOF
cat << 'EOF' > hello.txt
Hello, GitHub!
This is my first file
EOF
```

### 2. Initialize Git repository
```bash
# Navigate to your project folder
cd /path/to/your/folder

# Initialize Git
git init
```

### 3. Add and commit
```bash
# Add file to staging
git add hello.txt

# Make your first commit
git commit -m "Add hello.txt file"
```

### 4. Connect to GitHub
```bash
# Replace with your GitHub URL
git remote add origin https://github.com/your-username/your-repo.git
```

### 5. Push to GitHub
```bash
# Push your commits
git push -u origin main
```
💡 **Note**: Use `master` instead of `main` if your repo uses the old default branch.

---

## 🎯 Intermediate Workflow (Real Projects)

### 1. Create project structure
```bash
# Create directory structure
mkdir -p project/{src,tests,docs}
cd project

# Create multiple files
echo "console.log('Hello World');" > src/index.js
echo "def test_function(): pass" > tests/test.py
echo "# Project Documentation" > README.md
```

### 2. Set up Git properly
```bash
# Configure Git (do once)
git config --global user.name "Your Name"
git config --global user.email "your.email@example.com"

# Initialize and create initial commit
git init
git add .
git commit -m "Initial commit: Project setup"
```

### 3. Connect to existing GitHub repo
```bash
# Get your GitHub repo URL from github.com
git remote add origin https://github.com/your-username/your-repo.git
```

### 4. Branching strategy
```bash
# Create and switch to development branch
git checkout -b develop

# Make changes on develop
git add src/new-feature.js
git commit -m "Add new feature"

# Push branch
git push -u origin develop
```

---

## 🏆 Advanced Workflow (Professional DevOps)

### 1. Create project with GitHub CLI
```bash
# Install GitHub CLI (gh) if not installed
# macOS: brew install gh
# Ubuntu: apt install gh
# Then authenticate
gh auth login

# Create repo on GitHub and clone locally
gh repo create your-username/your-repo --public
cd your-repo
```

### 2. Advanced project setup
```bash
# Create comprehensive project structure
mkdir -p {src/{components,services,utils},tests/{unit,integration},docs,scripts,config}
cd src
npm init -y  # or pip init for Python
npm install express --save
```

### 3. Git workflow with branches
```bash
# Create feature branch
git checkout -b feature/awesome-component

# Make multiple commits
git add .
git commit -m "Add component structure"
git add src/components/awesome.js
git commit -m "Implement awesome component"

# Rebase onto main before merge
git fetch origin
git rebase origin/main

# Create pull request via CLI
gh pr create --title "Add awesome component" --body "Implements new component with tests"
```

### 4. Automated commits with GitHub Actions
```bash
# Create .github/workflows/ci.yml
cat << 'EOF' > .github/workflows/ci.yml
name: CI
on: [push, pull_request]
jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - uses: actions/setup-node@v3
        with:
          node-version: '18'
      - run: npm install
      - run: npm test
EOF

git add .
git commit -m "Add GitHub Actions CI pipeline"
git push origin develop
```

### 5. Using SSH keys (more secure)
```bash
# Generate SSH key (if not exists)
ssh-keygen -t ed25529 -C "your.email@example.com"

# Add to GitHub
gh ssh-key add ~/.ssh/id_ed25529.pub

# Use SSH remote
git remote set-url origin git@github.com:your-username/your-repo.git
```

### 6. Advanced Git operations
```bash
# Stash uncommitted changes
git stash push -m "Work in progress"

# Apply and pop stash
git stash apply
git stash pop

# Cherry-pick commits
git cherry-pick abc123def456

# Reset to specific commit
git reset --hard abc123

# Interactive rebase
git rebase -i HEAD~3
```

---

## 🛠️ Bonus: Using GitHub Web UI

### Create new file via browser:
1. Go to `github.com/your-username/your-repo`
2. Click `Add file` → `Create new file`
3. Name: `new-file.txt`
4. Content: Add your text
5. Click `Commit new file`

### Upload existing file:
1. Click `Add file` → `Upload files`
2. Drag & drop files or select from computer
3. Add commit message
4. Click `Commit changes`

---

## 📋 Quick Reference Commands

| Task | Command |
|------|---------|
| Create file | `echo "content" > filename` |
| Initialize repo | `git init && git add . && git commit -m "init"` |
| Add remote | `git remote add origin URL` |
| Push changes | `git push origin branch-name` |
| Create PR | `gh pr create --title "Title" --body "Description"` |
| Check status | `git status` |
| View history | `git log --oneline` |

---

## 🎯 Pro Tips

1. **Always pull before push**: `git pull origin main`
2. **Use `.gitignore`**: `echo "node_modules/" > .gitignore`
3. **Use branches**: Never commit directly to `main`/`master`
4. **Use pull requests**: Always for team collaboration
5. **Backup**: `git clone` to backup your work

*This document was automatically generated and pushed to GitHub.*

---

## 📞 Next Steps

1. Clone this repository locally
2. Make changes as needed
3: Follow this guide to push updates

Happy DevOps! 🚀