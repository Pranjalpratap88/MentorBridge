# ═══════════════════════════════════════════════════════════════════════════
# MentorBridge - Safe GitHub Push Script
# ═══════════════════════════════════════════════════════════════════════════
# This script safely prepares and pushes your code to GitHub
# It performs security checks before pushing
# ═══════════════════════════════════════════════════════════════════════════

Write-Host "`n╔═══════════════════════════════════════════════════════════════╗" -ForegroundColor Cyan
Write-Host "║   MentorBridge - GitHub Push Script                          ║" -ForegroundColor Cyan
Write-Host "╚═══════════════════════════════════════════════════════════════╝`n" -ForegroundColor Cyan

# ───────────────────────────────────────────────────────────────────────────
# 1. Security Checks
# ───────────────────────────────────────────────────────────────────────────

Write-Host "🔒 Running security checks..." -ForegroundColor Yellow

# Check if application.properties is git-ignored
Write-Host "`n  Checking application.properties is git-ignored..." -ForegroundColor Gray
$gitIgnored = git check-ignore backEnd/src/main/resources/application.properties
if ($gitIgnored) {
    Write-Host "  ✅ application.properties is properly git-ignored" -ForegroundColor Green
} else {
    Write-Host "  ❌ WARNING: application.properties is NOT git-ignored!" -ForegroundColor Red
    Write-Host "  This file contains sensitive credentials!" -ForegroundColor Red
    $continue = Read-Host "`n  Do you want to continue anyway? (yes/no)"
    if ($continue -ne "yes") {
        Write-Host "`n  ❌ Push cancelled for security reasons." -ForegroundColor Red
        exit 1
    }
}

# Check for staged sensitive files
Write-Host "`n  Checking for staged sensitive files..." -ForegroundColor Gray
$staged = git diff --cached --name-only
$sensitivePatterns = @("application.properties", ".env", "uploads/", "*.log", "target/", "dist/", "node_modules/")
$foundSensitive = $false

foreach ($file in $staged) {
    foreach ($pattern in $sensitivePatterns) {
        if ($file -like "*$pattern*") {
            Write-Host "  ⚠️  Found: $file" -ForegroundColor Yellow
            $foundSensitive = $true
        }
    }
}

if ($foundSensitive) {
    Write-Host "`n  ❌ WARNING: Sensitive files found in staging area!" -ForegroundColor Red
    $continue = Read-Host "`n  Review the files above. Continue? (yes/no)"
    if ($continue -ne "yes") {
        Write-Host "`n  ❌ Push cancelled. Review and unstage sensitive files." -ForegroundColor Red
        exit 1
    }
} else {
    Write-Host "  ✅ No sensitive files in staging area" -ForegroundColor Green
}

# ───────────────────────────────────────────────────────────────────────────
# 2. Repository Status
# ───────────────────────────────────────────────────────────────────────────

Write-Host "`n📊 Checking repository status..." -ForegroundColor Yellow

# Check current branch
$currentBranch = git branch --show-current
Write-Host "  Current branch: $currentBranch" -ForegroundColor Cyan

# Check for uncommitted changes
$status = git status --short
if ($status) {
    Write-Host "`n  📝 Uncommitted changes found:" -ForegroundColor Yellow
    git status --short
    
    $choice = Read-Host "`n  What would you like to do?
  1) Stage and commit all changes
  2) Review changes first
  3) Cancel push
  Enter choice (1/2/3)"
    
    switch ($choice) {
        "1" {
            Write-Host "`n  Staging all changes..." -ForegroundColor Gray
            git add .
        }
        "2" {
            Write-Host "`n  Opening git status..." -ForegroundColor Gray
            git status
            Write-Host "`n  Review complete. Run this script again when ready." -ForegroundColor Yellow
            exit 0
        }
        "3" {
            Write-Host "`n  ❌ Push cancelled." -ForegroundColor Red
            exit 0
        }
        default {
            Write-Host "`n  ❌ Invalid choice. Push cancelled." -ForegroundColor Red
            exit 1
        }
    }
}

# ───────────────────────────────────────────────────────────────────────────
# 3. Commit Message
# ───────────────────────────────────────────────────────────────────────────

Write-Host "`n📝 Creating commit..." -ForegroundColor Yellow

# Check if there are staged changes to commit
$staged = git diff --cached --name-only
if (-not $staged) {
    Write-Host "  ℹ️  No staged changes to commit." -ForegroundColor Gray
} else {
    $useDefault = Read-Host "`n  Use default commit message? (yes/no)"
    
    if ($useDefault -eq "yes") {
        $commitMessage = @"
feat: MongoDB Atlas migration and UX improvements

Major Changes:
- Migrated database from MySQL to MongoDB Atlas
- Converted all entities to MongoDB documents
- Updated repositories to MongoRepository
- Fixed role-based access control for responses
- Fixed navigation back button functionality
- Updated all documentation for MongoDB

Database: MongoDB Atlas (cloud NoSQL)
Backend: Spring Boot 3.2.4 + Spring Data MongoDB
Frontend: React 18 + Tailwind CSS + Vite

Breaking Changes:
- Database platform changed (MySQL → MongoDB)
- Entity IDs changed from Long to String (ObjectId)
- Manual cascade operations required
- Configuration format changed

Security:
- application.properties git-ignored
- Only templates with placeholders committed
- Comprehensive .gitignore rules applied
"@
    } else {
        $commitMessage = Read-Host "`n  Enter commit message"
    }
    
    Write-Host "`n  Committing changes..." -ForegroundColor Gray
    git commit -m $commitMessage
    
    if ($LASTEXITCODE -eq 0) {
        Write-Host "  ✅ Changes committed successfully" -ForegroundColor Green
    } else {
        Write-Host "  ❌ Commit failed!" -ForegroundColor Red
        exit 1
    }
}

# ───────────────────────────────────────────────────────────────────────────
# 4. Push to GitHub
# ───────────────────────────────────────────────────────────────────────────

Write-Host "`n🚀 Ready to push..." -ForegroundColor Yellow

$pushChoice = Read-Host "`n  Choose push destination:
  1) Push to current branch ($currentBranch)
  2) Create and push to feature branch
  3) Cancel push
  Enter choice (1/2/3)"

switch ($pushChoice) {
    "1" {
        Write-Host "`n  Pushing to $currentBranch..." -ForegroundColor Gray
        git push origin $currentBranch
        
        if ($LASTEXITCODE -eq 0) {
            Write-Host "`n  ✅ Successfully pushed to $currentBranch!" -ForegroundColor Green
        } else {
            Write-Host "`n  ❌ Push failed!" -ForegroundColor Red
            exit 1
        }
    }
    "2" {
        $featureBranch = Read-Host "`n  Enter feature branch name (e.g., mongodb-migration)"
        
        Write-Host "`n  Creating and switching to branch: $featureBranch..." -ForegroundColor Gray
        git checkout -b $featureBranch
        
        Write-Host "  Pushing to $featureBranch..." -ForegroundColor Gray
        git push -u origin $featureBranch
        
        if ($LASTEXITCODE -eq 0) {
            Write-Host "`n  ✅ Successfully pushed to $featureBranch!" -ForegroundColor Green
            Write-Host "`n  📋 Next steps:" -ForegroundColor Cyan
            Write-Host "    1. Go to GitHub repository" -ForegroundColor Gray
            Write-Host "    2. Create a Pull Request from $featureBranch to main" -ForegroundColor Gray
            Write-Host "    3. Review and merge when ready" -ForegroundColor Gray
        } else {
            Write-Host "`n  ❌ Push failed!" -ForegroundColor Red
            exit 1
        }
    }
    "3" {
        Write-Host "`n  ❌ Push cancelled." -ForegroundColor Red
        exit 0
    }
    default {
        Write-Host "`n  ❌ Invalid choice. Push cancelled." -ForegroundColor Red
        exit 1
    }
}

# ───────────────────────────────────────────────────────────────────────────
# 5. Post-Push Verification
# ───────────────────────────────────────────────────────────────────────────

Write-Host "`n✅ Push complete!" -ForegroundColor Green
Write-Host "`n📋 Post-push checklist:" -ForegroundColor Cyan
Write-Host "  1. Verify files on GitHub repository" -ForegroundColor Gray
Write-Host "  2. Check that application.properties is NOT visible" -ForegroundColor Gray
Write-Host "  3. Verify application.properties.template IS present" -ForegroundColor Gray
Write-Host "  4. Review GitHub Actions (if configured)" -ForegroundColor Gray
Write-Host "  5. Check for any security alerts from GitHub" -ForegroundColor Gray

Write-Host "`n🎉 Your MentorBridge project is now on GitHub!" -ForegroundColor Green
Write-Host "`n╔═══════════════════════════════════════════════════════════════╗" -ForegroundColor Cyan
Write-Host "║   Done!                                                       ║" -ForegroundColor Cyan
Write-Host "╚═══════════════════════════════════════════════════════════════╝`n" -ForegroundColor Cyan
