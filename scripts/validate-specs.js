const fs = require('fs');
const path = require('path');
const yaml = require('js-yaml');

const specsDir = path.join(__dirname, '..', 'docs', 'specs');
const dirsToCheck = ['in-progress', 'backlog', 'archive'];

let hasErrors = false;
let totalChecked = 0;
let totalErrors = 0;

function validateYaml(filePath) {
  try {
    const content = fs.readFileSync(filePath, 'utf8');
    const doc = yaml.load(content);
    
    if (!doc.metadata || !doc.metadata.id) {
      console.error(`❌ ${filePath}: Missing metadata.id`);
      return false;
    }
    
    const fileName = path.basename(filePath, '.yaml');
    if (doc.metadata.id !== fileName) {
      console.error(`❌ ${filePath}: metadata.id "${doc.metadata.id}" does not match filename "${fileName}"`);
      return false;
    }
    
    if (!doc.spec && !doc.problem && !doc.context) {
      console.warn(`⚠️  ${filePath}: Missing 'spec', 'problem' or 'context' section`);
    }
    
    return true;
  } catch (error) {
    console.error(`❌ ${filePath}: ${error.message}`);
    return false;
  }
}

console.log('🔍 Validating spec files...\n');

dirsToCheck.forEach(dir => {
  const dirPath = path.join(specsDir, dir);
  if (!fs.existsSync(dirPath)) {
    return;
  }
  
  const files = fs.readdirSync(dirPath)
    .filter(f => f.endsWith('.yaml') || f.endsWith('.yml'));
  
  if (files.length === 0) {
    return;
  }
  
  console.log(`📁 Checking ${dir}/`);
  files.forEach(file => {
    totalChecked++;
    const filePath = path.join(dirPath, file);
    if (!validateYaml(filePath)) {
      hasErrors = true;
      totalErrors++;
    } else {
      console.log(`  ✓ ${file}`);
    }
  });
  console.log('');
});

console.log(`\n📊 Summary: ${totalChecked} files checked, ${totalErrors} errors`);

if (hasErrors) {
  process.exit(1);
} else {
  console.log('✅ All spec files are valid!');
  process.exit(0);
}







