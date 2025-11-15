const fs = require('fs');
const path = require('path');
const yaml = require('js-yaml');

const specsDir = path.join(__dirname, '..', 'docs', 'specs');
const dirs = [
  { name: 'in-progress', label: '🚧 Em Progresso' },
  { name: 'backlog', label: '📋 Backlog' },
  { name: 'archive', label: '📦 Arquivo' }
];

function getSpecInfo(filePath) {
  try {
    const content = fs.readFileSync(filePath, 'utf8');
    const doc = yaml.load(content);
    const metadataTitle = doc.metadata?.title;
    const sectionTitle = doc.spec?.title || doc.problem?.title || doc.context?.problemStatement;
    return {
      id: doc.metadata?.id || 'N/A',
      title: sectionTitle || metadataTitle || 'Sem título',
      status: doc.metadata?.status || 'N/A'
    };
  } catch (error) {
    return { id: path.basename(filePath), title: 'Erro ao ler', status: 'Erro' };
  }
}

console.log('📚 Catálogo de Especificações\n');
console.log('='.repeat(60));

dirs.forEach(({ name, label }) => {
  const dirPath = path.join(specsDir, name);
  if (!fs.existsSync(dirPath)) {
    return;
  }
  
  const files = fs.readdirSync(dirPath)
    .filter(f => f.endsWith('.yaml') || f.endsWith('.yml'))
    .sort();
  
  if (files.length === 0) {
    return;
  }
  
  console.log(`\n${label} (${files.length})`);
  console.log('-'.repeat(60));
  
  files.forEach(file => {
    const filePath = path.join(dirPath, file);
    const info = getSpecInfo(filePath);
    console.log(`  ${info.id}`);
    console.log(`    └─ ${info.title}`);
  });
});

console.log('\n' + '='.repeat(60));







