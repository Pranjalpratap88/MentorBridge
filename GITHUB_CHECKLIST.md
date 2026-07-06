# GitHub Push Checklist

## ✅ Files/Folders TO PUSH

### Root Level
- ✅ `.gitignore` - Git ignore rules
- ✅ `README.md` - Project overview
- ✅ `SETUP_GUIDE.md` - Setup instructions
- ✅ `TECHNICAL_DOCUMENTATION.md` - Technical docs

### Backend (`backEnd/`)
- ✅ `src/` - All source code
- ✅ `pom.xml` - Maven configuration
- ✅ `src/main/resources/application.properties.template` - Config template
- ✅ `mentor_level_migration.sql` - Database migration script
- ✅ `.mvn/` - Maven wrapper (if exists)
- ✅ `mvnw`, `mvnw.cmd` - Maven wrapper scripts

### Frontend (`frontEnd/`)
- ✅ `src/` - All source code
- ✅ `public/` - Static assets
- ✅ `package.json` - NPM dependencies
- ✅ `package-lock.json` - Locked dependencies
- ✅ `vite.config.js` - Vite configuration
- ✅ `eslint.config.js` - ESLint configuration
- ✅ `index.html` - Entry HTML

### Datasets
- ✅ `datasets/data/` - College data JSON files

### IDE Configuration (Optional)
- ✅ `.vscode/extensions.json` - Recommended extensions
- ✅ `.vscode/settings.json` - Workspace settings (non-sensitive)

---

## ❌ Files/Folders NOT TO PUSH

### ⚠️ CRITICAL - Contains Secrets
- ❌ `backEnd/src/main/resources/application.properties` - **DATABASE PASSWORDS, JWT SECRETS, EMAIL PASSWORDS**
- ❌ `.env` - Environment variables
- ❌ `.env.local` - Local environment variables
- ❌ Any file with `credentials`, `secrets`, or `password` in name

### Build Artifacts
- ❌ `backEnd/target/` - Maven build output
- ❌ `frontEnd/dist/` - Vite build output
- ❌ `frontEnd/build/` - Alternative build output
- ❌ `*.class`, `*.jar`, `*.war` - Compiled files

### Dependencies
- ❌ `frontEnd/node_modules/` - NPM packages (1GB+)
- ❌ `backEnd/.mvn/wrapper/maven-wrapper.jar` - Can be regenerated

### User Generated Content
- ❌ `backEnd/uploads/` - User uploaded files (resumes, images)
- ❌ `backEnd/uploads/**/*` - All uploaded content

### Development Files
- ❌ `backEnd/create_test_user.sql` - Test data scripts
- ❌ `backEnd/create_mentor_test_users.sql` - Test data scripts
- ❌ `backEnd/*_test*.sql` - Any test SQL files

### IDE/Editor Specific
- ❌ `.idea/` - IntelliJ IDEA settings
- ❌ `.vscode/*` (except extensions.json)
- ❌ `*.iml`, `*.ipr`, `*.iws` - IntelliJ files
- ❌ `.settings/`, `.project`, `.classpath` - Eclipse files

### Logs
- ❌ `*.log` - All log files
- ❌ `logs/` - Log directories
- ❌ `.github/modernize/` - Development artifacts

### OS Files
- ❌ `.DS_Store` - macOS metadata
- ❌ `Thumbs.db` - Windows thumbnails
- ❌ `Desktop.ini` - Windows folder settings

### Temporary Files
- ❌ `*.tmp`, `*.temp` - Temporary files
- ❌ `*.swp`, `*.swo` - Vim swap files
- ❌ `*~` - Backup files
- ❌ `.cache/` - Cache directories

---

## 🔍 Pre-Push Verification

### 1. Check for Sensitive Data
```bash
# Search for potential secrets
grep -r "password" --include="*.properties" --include="*.yml" backEnd/src/main/resources/
grep -r "secret" --include="*.properties" --include="*.yml" backEnd/src/main/resources/
grep -r "jdbc:mysql" --include="*.java" backEnd/src/
```

### 2. Verify .gitignore is Working
```bash
git status

# Should NOT show:
# - application.properties
# - node_modules/
# - target/
# - dist/
# - uploads/
# - *.log
```

### 3. Check File Sizes
```bash
# List large files (>1MB)
find . -type f -size +1M

# Should NOT include:
# - JAR files
# - node_modules files
# - Uploaded PDFs
```

### 4. Review Staged Files
```bash
git add -A
git status

# Review the list carefully
# Unstage sensitive files if needed:
git reset HEAD path/to/sensitive/file
```

---

## 🚨 Emergency: Accidentally Pushed Secrets

If you accidentally pushed sensitive data:

### 1. Immediately Rotate All Secrets
- Change database password
- Generate new JWT secret
- Generate new Gmail app password
- Update application.properties locally

### 2. Remove from Git History
```bash
# Remove file from history (DANGER: Rewrites history)
git filter-branch --force --index-filter \
  "git rm --cached --ignore-unmatch backEnd/src/main/resources/application.properties" \
  --prune-empty --tag-name-filter cat -- --all

# Force push (if repository is private and you're the only developer)
git push origin --force --all
```

### 3. Alternative: Use BFG Repo-Cleaner
```bash
# Download BFG: https://rtyley.github.io/bfg-repo-cleaner/
java -jar bfg.jar --delete-files application.properties
git reflog expire --expire=now --all
git gc --prune=now --aggressive
git push --force
```

### 4. Report if Public Repository
- If repository is public, assume secrets are compromised
- Rotate ALL credentials immediately
- Consider deleting and recreating repository

---

## ✅ Safe Push Commands

### First Time Push
```bash
# Verify .gitignore is working
git status

# Add files
git add .

# Review what will be committed
git status

# Commit with meaningful message
git commit -m "Initial commit: MentorBridge project setup"

# Push to GitHub
git push -u origin main
```

### Subsequent Pushes
```bash
# Check status
git status

# Add specific files or all
git add .

# Commit
git commit -m "feat: Add new feature"

# Push
git push
```

---

## 📝 Commit Message Guidelines

### Format
```
<type>(<scope>): <subject>

<body>

<footer>
```

### Types
- `feat`: New feature
- `fix`: Bug fix
- `docs`: Documentation changes
- `style`: Code style changes (formatting)
- `refactor`: Code refactoring
- `test`: Adding tests
- `chore`: Maintenance tasks

### Examples
```bash
git commit -m "feat(auth): Add JWT authentication"
git commit -m "fix(query): Fix search functionality"
git commit -m "docs: Update setup guide"
git commit -m "refactor(user): Simplify user service logic"
```

---

## 🔒 Security Best Practices

### 1. Never Commit
- Passwords
- API keys
- JWT secrets
- Database credentials
- Email passwords
- Private keys (.pem, .key files)

### 2. Use Environment Variables
```java
// Bad
String password = "MyPassword123";

// Good
String password = System.getenv("DB_PASSWORD");
```

### 3. Use .env Files (Never Commit)
```properties
# .env (in .gitignore)
DB_PASSWORD=secret123
JWT_SECRET=supersecret
EMAIL_PASSWORD=apppassword
```

### 4. Use Config Templates
- Provide `.template` files
- Document required variables
- Include setup instructions

---

## 📊 Repository Size Guidelines

### Recommended Sizes
- **Total Repository**: < 100 MB
- **Single File**: < 10 MB
- **Single Commit**: < 50 MB

### If Repository is Too Large
1. Remove node_modules (should be in .gitignore)
2. Remove build artifacts (target/, dist/)
3. Remove uploaded files (uploads/)
4. Use Git LFS for large files (if necessary)

---

## ✅ Final Checklist Before Push

- [ ] `.gitignore` is properly configured
- [ ] `application.properties` is NOT staged
- [ ] No `.env` files are staged
- [ ] No secrets in code
- [ ] No test data SQL files
- [ ] No uploaded user files
- [ ] No node_modules folder
- [ ] No build artifacts (target/, dist/)
- [ ] No log files
- [ ] No IDE-specific files
- [ ] `application.properties.template` is present
- [ ] `SETUP_GUIDE.md` is complete
- [ ] `README.md` is updated
- [ ] All tests pass
- [ ] Code is formatted

---

## 🎯 Quick Commands

### Check what's ignored
```bash
git status --ignored
```

### See what will be pushed
```bash
git diff origin/main
```

### Unstage all files
```bash
git reset HEAD
```

### Remove from staging
```bash
git reset HEAD path/to/file
```

### Check repository size
```bash
git count-objects -vH
```

---

**Remember**: Once pushed to public repository, consider all data compromised. Always verify before pushing!

---

**Last Updated**: January 2026  
**Status**: ✅ Ready for Review
