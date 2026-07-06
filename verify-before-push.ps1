# ══════════════════════════════════════════════════════════════════════════════
# MentorBridge - Pre-Push Verification Script
# ══════════════════════════════════════════════════════════════════════════════
# 
# This script verifies that your repository is safe to push to GitHub
# Run this before pushing: .\verify-before-push.ps1
#
# ══════════════════════════════════════════════════════════════════════════════

Write-Host "═══════════════════════════════════════════════════════════" -ForegroundColor Cyan
Write-Host "  MentorBridge - Pre-Push Verification Script" -ForegroundColor Cyan
Write-Host "═══════════════════════════════════════════════════════════" -ForegroundColor Cyan
Write-Host ""

$hasErrors = $false
$hasWarnings = $false

# ── Check 1: .gitignore exists ────────────────────────────────────────────────
Write-Host "[1/10] Checking .gitignore file..." -ForegroundColor Yellow
if (Test-Path ".gitignore") {
    Write-Host "  ✓ .gitignore found" -ForegroundColor Green
} else {
    Write-Host "  ✗ .gitignore NOT found!" -ForegroundColor Red
    $hasErrors = $true
}
Write-Host ""

# ── Check 2: application.properties is NOT staged ─────────────────────────────
Write-Host "[2/10] Checking for sensitive files..." -ForegroundColor Yellow
$appProps = "backEnd\src\main\resources\application.properties"
if (Test-Path $appProps) {
    Write-Host "  ⚠ application.properties exists (this is OK if in .gitignore)" -ForegroundColor Yellow
    $gitCheck = git ls-files --error-unmatch $appProps 2>$null
    if ($LASTEXITCODE -eq 0) {
        Write-Host "  ✗ ERROR: application.properties is tracked by Git!" -ForegroundColor Red
        Write-Host "    Run: git rm --cached $appProps" -ForegroundColor Red
        $hasErrors = $true
    } else {
        Write-Host "  ✓ application.properties is properly ignored" -ForegroundColor Green
    }
} else {
    Write-Host "  ℹ application.properties doesn't exist (will be created from template)" -ForegroundColor Cyan
}
Write-Host ""

# ── Check 3: application.properties.template exists ───────────────────────────
Write-Host "[3/10] Checking for config template..." -ForegroundColor Yellow
$appTemplate = "backEnd\src\main\resources\application.properties.template"
if (Test-Path $appTemplate) {
    Write-Host "  ✓ application.properties.template found" -ForegroundColor Green
} else {
    Write-Host "  ✗ application.properties.template NOT found!" -ForegroundColor Red
    Write-Host "    This file is needed for other developers to configure the app" -ForegroundColor Red
    $hasErrors = $true
}
Write-Host ""

# ── Check 4: node_modules is NOT tracked ──────────────────────────────────────
Write-Host "[4/10] Checking node_modules..." -ForegroundColor Yellow
if (Test-Path "frontEnd\node_modules") {
    $gitCheck = git ls-files --error-unmatch "frontEnd\node_modules" 2>$null
    if ($LASTEXITCODE -eq 0) {
        Write-Host "  ✗ ERROR: node_modules is tracked by Git!" -ForegroundColor Red
        Write-Host "    Run: git rm -r --cached frontEnd\node_modules" -ForegroundColor Red
        $hasErrors = $true
    } else {
        Write-Host "  ✓ node_modules is properly ignored" -ForegroundColor Green
    }
} else {
    Write-Host "  ℹ node_modules doesn't exist (run: npm install)" -ForegroundColor Cyan
}
Write-Host ""

# ── Check 5: target is NOT tracked ────────────────────────────────────────────
Write-Host "[5/10] Checking Maven target..." -ForegroundColor Yellow
if (Test-Path "backEnd\target") {
    $gitCheck = git ls-files --error-unmatch "backEnd\target" 2>$null
    if ($LASTEXITCODE -eq 0) {
        Write-Host "  ✗ ERROR: target directory is tracked by Git!" -ForegroundColor Red
        Write-Host "    Run: git rm -r --cached backEnd\target" -ForegroundColor Red
        $hasErrors = $true
    } else {
        Write-Host "  ✓ target directory is properly ignored" -ForegroundColor Green
    }
} else {
    Write-Host "  ℹ target directory doesn't exist (will be created on build)" -ForegroundColor Cyan
}
Write-Host ""

# ── Check 6: uploads is NOT tracked ───────────────────────────────────────────
Write-Host "[6/10] Checking uploads directory..." -ForegroundColor Yellow
if (Test-Path "backEnd\uploads") {
    $gitCheck = git ls-files --error-unmatch "backEnd\uploads" 2>$null
    if ($LASTEXITCODE -eq 0) {
        Write-Host "  ✗ ERROR: uploads directory is tracked by Git!" -ForegroundColor Red
        Write-Host "    Run: git rm -r --cached backEnd\uploads" -ForegroundColor Red
        $hasErrors = $true
    } else {
        Write-Host "  ✓ uploads directory is properly ignored" -ForegroundColor Green
    }
} else {
    Write-Host "  ℹ uploads directory doesn't exist (will be created at runtime)" -ForegroundColor Cyan
}
Write-Host ""

# ── Check 7: No .env files tracked ────────────────────────────────────────────
Write-Host "[7/10] Checking for .env files..." -ForegroundColor Yellow
$envFiles = git ls-files | Select-String -Pattern "\.env"
if ($envFiles) {
    Write-Host "  ✗ ERROR: .env files are tracked!" -ForegroundColor Red
    $envFiles | ForEach-Object { Write-Host "    - $_" -ForegroundColor Red }
    Write-Host "    Run: git rm --cached <file>" -ForegroundColor Red
    $hasErrors = $true
} else {
    Write-Host "  ✓ No .env files tracked" -ForegroundColor Green
}
Write-Host ""

# ── Check 8: Check for common secret patterns ─────────────────────────────────
Write-Host "[8/10] Scanning for potential secrets in staged files..." -ForegroundColor Yellow
$stagedFiles = git diff --cached --name-only
if ($stagedFiles) {
    $foundSecrets = $false
    
    foreach ($file in $stagedFiles) {
        if (Test-Path $file) {
            $content = Get-Content $file -Raw -ErrorAction SilentlyContinue
            if ($content) {
                if ($content -match 'password\s*=\s*["\'](?!YOUR_|<|{)[\w@#$%^&*()]+["\']' -or
                    $content -match 'secret\s*=\s*["\'](?!YOUR_|<|{)[\w@#$%^&*()]+["\']' -or
                    $content -match 'jdbc:mysql://.*:.*@') {
                    Write-Host "  ⚠ WARNING: Potential secret found in: $file" -ForegroundColor Yellow
                    $foundSecrets = $true
                    $hasWarnings = $true
                }
            }
        }
    }
    
    if (-not $foundSecrets) {
        Write-Host "  ✓ No obvious secrets found in staged files" -ForegroundColor Green
    }
} else {
    Write-Host "  ℹ No files staged for commit" -ForegroundColor Cyan
}
Write-Host ""

# ── Check 9: Documentation files exist ────────────────────────────────────────
Write-Host "[9/10] Checking documentation files..." -ForegroundColor Yellow
$docs = @("README.md", "SETUP_GUIDE.md", "GITHUB_CHECKLIST.md", "PRE_PUSH_SUMMARY.md")
$missingDocs = @()
foreach ($doc in $docs) {
    if (-not (Test-Path $doc)) {
        $missingDocs += $doc
    }
}
if ($missingDocs.Count -gt 0) {
    Write-Host "  ⚠ Missing documentation files:" -ForegroundColor Yellow
    $missingDocs | ForEach-Object { Write-Host "    - $_" -ForegroundColor Yellow }
    $hasWarnings = $true
} else {
    Write-Host "  ✓ All documentation files present" -ForegroundColor Green
}
Write-Host ""

# ── Check 10: Git status ──────────────────────────────────────────────────────
Write-Host "[10/10] Checking git status..." -ForegroundColor Yellow
$status = git status --porcelain
if ($status) {
    $fileCount = ($status | Measure-Object).Count
    Write-Host "  ℹ $fileCount file(s) with changes" -ForegroundColor Cyan
    
    # Check for concerning files
    $concerningFiles = $status | Where-Object { 
        $_ -match "application\.properties(?!\.template)" -or 
        $_ -match "\.env" -or 
        $_ -match "node_modules" -or
        $_ -match "target/" -or
        $_ -match "uploads/"
    }
    
    if ($concerningFiles) {
        Write-Host "  ⚠ WARNING: Concerning files detected:" -ForegroundColor Yellow
        $concerningFiles | ForEach-Object { Write-Host "    $_" -ForegroundColor Yellow }
        $hasWarnings = $true
    }
} else {
    Write-Host "  ℹ Working directory clean" -ForegroundColor Cyan
}
Write-Host ""

# ── Summary ───────────────────────────────────────────────────────────────────
Write-Host "═══════════════════════════════════════════════════════════" -ForegroundColor Cyan
Write-Host "  VERIFICATION SUMMARY" -ForegroundColor Cyan
Write-Host "═══════════════════════════════════════════════════════════" -ForegroundColor Cyan
Write-Host ""

if ($hasErrors) {
    Write-Host "  ✗ ERRORS FOUND - DO NOT PUSH!" -ForegroundColor Red
    Write-Host "    Please fix the errors above before pushing." -ForegroundColor Red
    Write-Host ""
    exit 1
} elseif ($hasWarnings) {
    Write-Host "  ⚠ WARNINGS FOUND - Review carefully" -ForegroundColor Yellow
    Write-Host "    Review warnings above before pushing." -ForegroundColor Yellow
    Write-Host "    If everything looks correct, you can proceed." -ForegroundColor Yellow
    Write-Host ""
    exit 0
} else {
    Write-Host "  ✓ ALL CHECKS PASSED!" -ForegroundColor Green
    Write-Host "    Repository is safe to push to GitHub." -ForegroundColor Green
    Write-Host ""
    Write-Host "  Next steps:" -ForegroundColor Cyan
    Write-Host "    1. Review changes: git status" -ForegroundColor White
    Write-Host "    2. Stage files: git add ." -ForegroundColor White
    Write-Host "    3. Commit: git commit -m 'Your message'" -ForegroundColor White
    Write-Host "    4. Push: git push -u origin main" -ForegroundColor White
    Write-Host ""
    exit 0
}
