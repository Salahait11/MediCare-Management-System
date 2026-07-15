const fs = require('fs');
const path = require('path');

const srcDir = path.join(__dirname, 'src', 'app');
const frFile = path.join(__dirname, 'src', 'assets', 'i18n', 'fr.json');
const enFile = path.join(__dirname, 'src', 'assets', 'i18n', 'en.json');

const frData = JSON.parse(fs.readFileSync(frFile, 'utf8'));
const enData = JSON.parse(fs.readFileSync(enFile, 'utf8'));

const keysUsed = new Set();

// Let's also check for language.instant
const regexes = [
    /'([A-Z0-9_]+\.[A-Z0-9_]+)'\s*\|\s*t/g,
    /"([A-Z0-9_]+\.[A-Z0-9_]+)"\s*\|\s*t/g,
    /this\.t\(['"]([A-Z0-9_]+\.[A-Z0-9_]+)['"]/g,
    /labelKey:\s*['"]([A-Z0-9_]+\.[A-Z0-9_]+)['"]/g,
    /language\.instant\(['"]([A-Z0-9_]+\.[A-Z0-9_]+)['"]/g,
    /instant\(['"]([A-Z0-9_]+\.[A-Z0-9_]+)['"]/g,
    // Catch cases like {{ 'KEY' | translate }} if they use translate pipe
    /['"]([A-Z0-9_]+\.[A-Z0-9_]+)['"]\s*\|\s*translate/g
];

function scanDir(dir) {
    const files = fs.readdirSync(dir);
    for (const file of files) {
        const fullPath = path.join(dir, file);
        if (fs.statSync(fullPath).isDirectory()) {
            scanDir(fullPath);
        } else if (fullPath.endsWith('.ts') || fullPath.endsWith('.html')) {
            const content = fs.readFileSync(fullPath, 'utf8');
            for (const regex of regexes) {
                let match;
                while ((match = regex.exec(content)) !== null) {
                    keysUsed.add(match[1]);
                }
            }
        }
    }
}

scanDir(srcDir);

const missingInFr = [];
const missingInEn = [];

for (const key of keysUsed) {
    if (!(key in frData)) missingInFr.push(key);
    if (!(key in enData)) missingInEn.push(key);
}

console.log('Missing in fr.json:', missingInFr.length > 0 ? missingInFr : 'None');
console.log('Missing in en.json:', missingInEn.length > 0 ? missingInEn : 'None');
