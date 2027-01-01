// syntax check for inline scripts in index.html
const fs=require('fs'),vm=require('vm');
const files=process.argv.slice(2); if(!files.length) files.push('index.html');
let html=''; for(const f of files){ html+='\n'+fs.readFileSync(f,'utf8'); }
const re=/<script\b([^>]*)>([\s\S]*?)<\/script>/gi;
let m,i=0,bad=0;
while((m=re.exec(html))){
  if(/\bsrc\s*=/.test(m[1])) continue;
  i++;
  try{ new vm.Script(m[2], {filename:'inline'+i}); }
  catch(e){ bad++; console.log('SYNTAX ERROR in inline script #'+i+': '+e.message); }
}
console.log(bad? 'FAIL ('+bad+' bad of '+i+')' : 'OK ('+i+' inline scripts)');
process.exit(bad?1:0);
