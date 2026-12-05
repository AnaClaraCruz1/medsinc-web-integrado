/* MEDSiNC Web — módulos integrados à API Spring e ao MySQL. */
(() => {
"use strict";
const menus=[
 ["dashboard","Painel","../dashboard.html"],["pacientes","Pacientes","cadastro-paciente.html"],["consultas","Consultas","modulos.html?mod=consultas"],["estoque","Medicamentos e estoque","modulos.html?mod=estoque"],["historico","Histórico médico","modulos.html?mod=historico"],["usuarios","Usuários","modulos.html?mod=usuarios"],["relatorios","Relatórios","modulos.html?mod=relatorios"],["backups","Backups","modulos.html?mod=backups"]
];
const configs={
 consultas:{title:"Consultas",desc:"Agende e acompanhe atendimentos salvos no banco de dados.",fields:[["paciente","Paciente","text",true],["profissional","Profissional","text",true],["data","Data","date",true],["hora","Horário","time",true],["status","Status","select",true,["Agendada","Realizada","Cancelada"]]],columns:["Paciente","Profissional","Data","Horário","Status"]},
 estoque:{title:"Medicamentos e estoque",desc:"Controle itens, quantidades e níveis mínimos no MySQL.",fields:[["nome","Medicamento / item","text",true],["quantidade","Quantidade atual","number",true],["unidade","Unidade de medida","text",true],["minimo","Estoque mínimo","number",true]],columns:["Item","Quantidade","Unidade","Mínimo","Situação"]},
 historico:{title:"Histórico médico",desc:"Consulte e registre anotações vinculadas a pacientes e médicos.",fields:[["paciente","Paciente","text",true],["profissional","Profissional responsável","text",true],["data","Data do registro","date",true],["descricao","Descrição","textarea",true]],columns:["Paciente","Profissional","Data","Descrição"]},
 usuarios:{title:"Usuários e perfis",desc:"Cadastre e consulte usuários com controle de acesso administrativo.",fields:[["nome","Nome","text",true],["email","E-mail","email",true],["perfil","Perfil de acesso","select",true,["Administrador","Médico","Recepcionista","Farmacêutico","Técnico"]],["situacao","Situação","select",true,["Ativo","Inativo"]]],columns:["Nome","E-mail","Perfil","Situação"]},
 backups:{title:"Backups",desc:"Gere cópias SQL de dados no servidor e consulte o histórico.",fields:[["descricao","Descrição","text",true],["responsavel","Responsável","text",true]],columns:["Descrição","Responsável","Data/Hora"]},
 relatorios:{title:"Relatórios",desc:"Indicadores e relatórios calculados a partir do banco de dados.",fields:[],columns:[]}
};
function esc(v){return String(v??"").replace(/[&<>"']/g,c=>({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;"}[c]))}
function dateBR(v){if(!v)return "—";const [y,m,d]=v.split("-");return d+"/"+m+"/"+y}
function init(){
 const nav=document.getElementById("module-nav"),content=document.getElementById("module-content");if(!nav||!content)return;
 const mod=new URLSearchParams(location.search).get("mod")||"consultas",cfg=configs[mod];
 nav.innerHTML=menus.map(([id,label,url])=>'<a class="nav-link '+(id===mod?'active':'')+'" href="'+url+'"><span aria-hidden="true">'+({dashboard:"▦",pacientes:"♙",consultas:"▣",estoque:"＋",historico:"▤",usuarios:"♧",relatorios:"▥",backups:"◷"}[id])+'</span>'+label+'</a>').join("");
 if(!cfg){content.innerHTML='<p>Módulo não encontrado.</p>';return}
 document.title=cfg.title+" | MEDSiNC";document.getElementById("module-title").textContent=cfg.title;document.getElementById("module-description").textContent=cfg.desc;
 if(mod==="consultas"){renderConsultasAPI(content);return}
 if(mod==="estoque"){renderEstoqueAPI(content);return}
 if(mod==="historico"){renderHistoricoAPI(content);return}
 if(mod==="usuarios"){renderUsuariosAPI(content);return}
 if(mod==="relatorios"){renderReportsAPI(content);return}
 if(mod==="backups"){renderBackupsAPI(content);return}
}
function renderConsultasAPI(root){
 root.innerHTML='<div class="module-toolbar"><div><h2>Agendar consulta</h2><p class="muted">Os registros são salvos no banco de dados. A alteração de status é exclusiva do administrador.</p></div><span class="module-count" id="consulta-count"></span></div><form id="consulta-form" class="module-form"><div class="module-fields"><div class="field"><label for="consulta-paciente">Paciente *</label><select id="consulta-paciente" required><option value="">Carregando pacientes...</option></select></div><div class="field"><label for="consulta-medico">Médico *</label><select id="consulta-medico" required><option value="">Carregando profissionais...</option></select></div><div class="field"><label for="consulta-data">Data *</label><input id="consulta-data" type="date" required></div><div class="field"><label for="consulta-hora">Horário *</label><input id="consulta-hora" type="time" required></div><div class="field"><label for="consulta-status">Status *</label><select id="consulta-status" required><option value="agendada">Agendada</option><option value="realizada">Realizada</option><option value="cancelada">Cancelada</option></select></div></div><div class="form-actions"><button class="button button-primary" type="submit">Salvar consulta</button></div><p class="form-feedback" id="consulta-feedback" role="status" aria-live="polite"></p></form><div class="module-list-head"><h2>Consultas cadastradas</h2><input id="consulta-filter" type="search" placeholder="Filtrar por paciente, médico ou status..." aria-label="Filtrar consultas"></div><div class="table-wrap"><table><thead><tr><th>ID</th><th>Paciente</th><th>Médico</th><th>Data</th><th>Horário</th><th>Status</th><th>Ações</th></tr></thead><tbody id="consulta-rows"></tbody></table></div>';
 const form=root.querySelector("#consulta-form"),feedback=root.querySelector("#consulta-feedback"),filter=root.querySelector("#consulta-filter"),patient=root.querySelector("#consulta-paciente"),doctor=root.querySelector("#consulta-medico"),rows=root.querySelector("#consulta-rows");
 const request=async(url,options={})=>{const method=(options.method||"GET").toUpperCase(),headers={...(options.headers||{})};if(["POST","PUT","PATCH","DELETE"].includes(method)){const tokenResponse=await fetch("/api/auth/csrf",{credentials:"same-origin"});if(!tokenResponse.ok)throw new Error("Não foi possível validar o token de segurança.");const token=await tokenResponse.json();headers["X-CSRF-TOKEN"]=token.token;}const response=await fetch(url,{credentials:"same-origin",...options,headers});if(response.status===401){window.location.replace("../");throw new Error("Sessão expirada.")}if(!response.ok){let message="Não foi possível concluir a operação.";try{const body=await response.json();message=body.detail||body.message||message}catch{}throw new Error(message)}const bodyText=await response.text();return bodyText?JSON.parse(bodyText):null};
 const dateBR=v=>{if(!v)return "—";const [y,m,d]=v.split("-");return d+"/"+m+"/"+y};
 let consultations=[],isAdmin=false;
 function draw(){
  const term=filter.value.toLocaleLowerCase("pt-BR");
  const list=consultations.filter(x=>(x.pacienteNome+" "+x.medicoNome+" "+x.status).toLocaleLowerCase("pt-BR").includes(term));
  root.querySelector("#consulta-count").textContent=consultations.length+" consulta(s)";
  rows.innerHTML=list.length?list.map(x=>{
   const status=String(x.status||"agendada").toLowerCase();
   const actions=isAdmin&&status==="agendada"
    ?'<button class="button button-quiet button-small" type="button" data-status="realizada" data-id="'+esc(x.id)+'">Marcar realizada</button> <button class="button button-quiet button-small" type="button" data-status="cancelada" data-id="'+esc(x.id)+'">Cancelar</button>'
    :'—';
   return '<tr><td>#'+esc(x.id)+'</td><td>'+esc(x.pacienteNome)+'</td><td>'+esc(x.medicoNome)+'</td><td>'+dateBR(x.data)+'</td><td>'+esc(String(x.hora).slice(0,5))+'</td><td>'+esc(({agendada:"Agendada",realizada:"Realizada",cancelada:"Cancelada"})[status]||status)+'</td><td>'+actions+'</td></tr>';
  }).join(""):'<tr><td colspan="7" class="empty-state">Nenhuma consulta encontrada.</td></tr>';
 }
 async function load(){
  try{
   const [patients,doctors,items,me]=await Promise.all([request("/api/pacientes"),request("/api/consultas/profissionais"),request("/api/consultas"),request("/api/auth/me")]);
   isAdmin=me.perfil==="administrador";
   patient.innerHTML='<option value="">Selecione o paciente</option>'+patients.map(x=>'<option value="'+esc(x.id)+'">'+esc(x.nome)+' (#'+esc(x.id)+')</option>').join("");
   doctor.innerHTML='<option value="">Selecione o médico</option>'+doctors.map(x=>'<option value="'+esc(x.id)+'">'+esc(x.nome)+'</option>').join("");
   consultations=items;draw();
   if(!doctors.length){feedback.textContent="Não há usuários com perfil médico cadastrados no banco.";feedback.className="form-feedback error"}
  }catch(error){feedback.textContent=error.message;feedback.className="form-feedback error"}
 }
 form.addEventListener("submit",async event=>{
  event.preventDefault();
  const selectedStatus=root.querySelector("#consulta-status").value,selectedDate=root.querySelector("#consulta-data").value,selectedTime=root.querySelector("#consulta-hora").value;
  const selectedAt=selectedDate&&selectedTime?new Date(selectedDate+"T"+selectedTime+":00"):null,now=new Date();
  if(selectedStatus==="agendada"&&selectedAt&&selectedAt<=now){feedback.textContent="Consultas agendadas devem ter data e horário futuros.";feedback.className="form-feedback error";return}
  if(selectedStatus==="realizada"&&selectedAt&&selectedAt>now){feedback.textContent="Uma consulta futura não pode ser marcada como realizada.";feedback.className="form-feedback error";return}
  const button=form.querySelector('button[type="submit"]');button.disabled=true;feedback.textContent="Salvando consulta no banco de dados...";feedback.className="form-feedback";
  try{await request("/api/consultas",{method:"POST",headers:{"Content-Type":"application/json"},body:JSON.stringify({pacienteId:Number(patient.value),medicoId:Number(doctor.value),data:selectedDate,hora:selectedTime,status:selectedStatus})});form.reset();feedback.textContent="Consulta cadastrada no banco de dados.";feedback.className="form-feedback";consultations=await request("/api/consultas");draw()}
  catch(error){feedback.textContent=error.message;feedback.className="form-feedback error"}finally{button.disabled=false}
 });
 rows.addEventListener("click",async event=>{
  const button=event.target.closest("button[data-status][data-id]");if(!button)return;
  const id=button.dataset.id,status=button.dataset.status;
  const confirmacao=status==="cancelada"?"Confirma o cancelamento desta consulta? O registro será mantido no histórico.":"Confirma que esta consulta foi realizada?";
  if(!window.confirm(confirmacao))return;
  button.disabled=true;feedback.textContent="Atualizando status da consulta...";feedback.className="form-feedback";
  try{await request("/api/consultas/"+encodeURIComponent(id)+"/status",{method:"PATCH",headers:{"Content-Type":"application/json"},body:JSON.stringify({status})});consultations=await request("/api/consultas");draw();feedback.textContent=status==="cancelada"?"Consulta cancelada. O registro foi preservado.":"Consulta marcada como realizada.";feedback.className="form-feedback"}
  catch(error){feedback.textContent=error.message;feedback.className="form-feedback error";button.disabled=false}
 });
 filter.addEventListener("input",draw);load();
}
async function api(url,options={}){
 const method=(options.method||"GET").toUpperCase();
 const headers={...(options.headers||{})};
 if(["POST","PUT","PATCH","DELETE"].includes(method)){
  const csrfResponse=await fetch("/api/auth/csrf",{credentials:"same-origin"});
  if(!csrfResponse.ok)throw new Error("Não foi possível validar o token de segurança.");
  const csrf=await csrfResponse.json();headers["X-CSRF-TOKEN"]=csrf.token;
 }
 const response=await fetch(url,{credentials:"same-origin",...options,headers});
 if(response.status===401){window.location.replace("../");throw new Error("Sessão expirada.")}
 if(!response.ok){let message="Não foi possível concluir a operação.";try{const body=await response.json();message=body.detail||body.message||message}catch{}throw new Error(message)}
 const bodyText=await response.text();return bodyText?JSON.parse(bodyText):null;
}
function feedback(root,message,error=false){const el=root.querySelector(".form-feedback");if(el){el.textContent=message;el.className="form-feedback"+(error?" error":"")}}
function renderEstoqueAPI(root){
 root.innerHTML='<div class="module-toolbar"><div><h2>Cadastro de item</h2><p class="muted">Estoque persistido no MySQL.</p></div><span id="stock-count" class="module-count"></span></div><form id="stock-form" class="module-form"><input type="hidden" name="id"><div class="module-fields"><div class="field"><label>Medicamento / item *</label><input name="nome" maxlength="150" required></div><div class="field"><label>Quantidade *</label><input name="quantidade" type="number" min="0" step="1" required></div><div class="field"><label>Unidade de medida *</label><input name="unidade" maxlength="50" required placeholder="un, caixa, ml..."></div><div class="field"><label>Estoque mínimo *</label><input name="minimo" type="number" min="0" step="1" required></div></div><div class="form-actions"><button class="button button-primary" type="submit">Salvar item</button><button class="button button-quiet" id="stock-cancel" type="button">Limpar</button></div><p class="form-feedback" role="status"></p></form><div class="module-list-head"><h2>Itens cadastrados</h2><input id="stock-filter" type="search" placeholder="Filtrar itens..." aria-label="Filtrar estoque"></div><div class="table-wrap"><table><thead><tr><th>ID</th><th>Item</th><th>Quantidade</th><th>Unidade</th><th>Mínimo</th><th>Situação</th><th>Ações</th></tr></thead><tbody id="stock-rows"></tbody></table></div>';
 const form=root.querySelector("#stock-form"),filter=root.querySelector("#stock-filter");let items=[];
 function clear(){form.reset();form.elements.id.value="";form.querySelector('button[type="submit"]').textContent="Salvar item"}
 function draw(){const term=filter.value.toLocaleLowerCase("pt-BR"),list=items.filter(x=>(x.nome+" "+x.unidade).toLocaleLowerCase("pt-BR").includes(term));root.querySelector("#stock-count").textContent=items.length+" item(ns)";root.querySelector("#stock-rows").innerHTML=list.length?list.map(x=>'<tr><td>#'+esc(x.id)+'</td><td>'+esc(x.nome)+'</td><td>'+esc(x.quantidade)+'</td><td>'+esc(x.unidade||"—")+'</td><td>'+esc(x.minimo)+'</td><td><span class="status-pill '+(x.situacao==="baixo"?"stock-low":"")+'">'+(x.situacao==="baixo"?"Estoque baixo":"Normal")+'</span></td><td><button class="button button-quiet button-small" data-edit="'+esc(x.id)+'" type="button">Editar</button> <button class="button button-quiet button-small" data-del="'+esc(x.id)+'" type="button">Excluir</button></td></tr>').join(""):'<tr><td colspan="7" class="empty-state">Nenhum item encontrado.</td></tr>'}
 async function load(){try{items=await api("/api/estoque");draw()}catch(e){feedback(root,e.message,true)}}
 form.addEventListener("submit",async e=>{e.preventDefault();const d=Object.fromEntries(new FormData(form));const payload={nome:d.nome,quantidade:Number(d.quantidade),unidade:d.unidade,minimo:Number(d.minimo)};try{if(d.id)await api("/api/estoque/"+d.id,{method:"PUT",headers:{"Content-Type":"application/json"},body:JSON.stringify(payload)});else await api("/api/estoque",{method:"POST",headers:{"Content-Type":"application/json"},body:JSON.stringify(payload)});clear();feedback(root,"Item salvo no banco de dados.");await load()}catch(err){feedback(root,err.message,true)}});
 root.querySelector("#stock-cancel").addEventListener("click",clear);
 root.querySelector("#stock-rows").addEventListener("click",async e=>{const edit=e.target.closest("[data-edit]"),del=e.target.closest("[data-del]");if(edit){const x=items.find(i=>String(i.id)===edit.dataset.edit);if(!x)return;for(const k of ["id","nome","quantidade","unidade","minimo"])form.elements[k].value=x[k]??"";form.querySelector('button[type="submit"]').textContent="Atualizar item";form.scrollIntoView({behavior:"smooth",block:"start"})}if(del&&confirm("Excluir este item do estoque?")){try{await api("/api/estoque/"+del.dataset.del,{method:"DELETE"});feedback(root,"Item excluído.");await load()}catch(err){feedback(root,err.message,true)}}});
 filter.addEventListener("input",draw);load();
}
function renderHistoricoAPI(root){
 root.innerHTML='<div class="module-toolbar"><div><h2>Novo registro clínico</h2><p class="muted">Anotações vinculadas a paciente e profissional reais.</p></div><span id="history-count" class="module-count"></span></div><form id="history-form" class="module-form"><div class="module-fields"><div class="field"><label>Paciente *</label><select name="pacienteId" required><option value="">Carregando...</option></select></div><div class="field"><label>Médico responsável *</label><select name="medicoId" required><option value="">Carregando...</option></select></div><div class="field"><label>Data do registro *</label><input name="data" type="date" required></div><div class="field field-span-2"><label>Descrição *</label><textarea name="descricao" rows="4" maxlength="10000" required></textarea></div></div><div class="form-actions"><button class="button button-primary" type="submit">Salvar histórico</button></div><p class="form-feedback" role="status"></p></form><div class="module-list-head"><h2>Histórico registrado</h2><input id="history-filter" type="search" placeholder="Buscar paciente, médico ou descrição..."></div><div class="table-wrap"><table><thead><tr><th>ID</th><th>Paciente</th><th>Profissional</th><th>Data</th><th>Descrição</th></tr></thead><tbody id="history-rows"></tbody></table></div>';
 const form=root.querySelector("#history-form"),filter=root.querySelector("#history-filter");let items=[];
 async function load(){try{const [patients,doctors,history]=await Promise.all([api("/api/pacientes"),api("/api/consultas/profissionais"),api("/api/historicos")]);form.elements.pacienteId.innerHTML='<option value="">Selecione o paciente</option>'+patients.map(x=>'<option value="'+esc(x.id)+'">'+esc(x.nome)+' (#'+esc(x.id)+')</option>').join("");form.elements.medicoId.innerHTML='<option value="">Selecione o médico</option>'+doctors.map(x=>'<option value="'+esc(x.id)+'">'+esc(x.nome)+'</option>').join("");items=history;draw()}catch(e){feedback(root,e.message,true)}}
 function draw(){const t=filter.value.toLocaleLowerCase("pt-BR"),list=items.filter(x=>(x.pacienteNome+" "+x.medicoNome+" "+x.descricao).toLocaleLowerCase("pt-BR").includes(t));root.querySelector("#history-count").textContent=items.length+" registro(s)";root.querySelector("#history-rows").innerHTML=list.length?list.map(x=>'<tr><td>#'+esc(x.id)+'</td><td>'+esc(x.pacienteNome)+'</td><td>'+esc(x.medicoNome)+'</td><td>'+dateBR(String(x.data).slice(0,10))+'</td><td>'+esc(x.descricao)+'</td></tr>').join(""):'<tr><td colspan="5" class="empty-state">Nenhum registro encontrado.</td></tr>'}
 form.addEventListener("submit",async e=>{e.preventDefault();const d=Object.fromEntries(new FormData(form));try{await api("/api/historicos",{method:"POST",headers:{"Content-Type":"application/json"},body:JSON.stringify({pacienteId:Number(d.pacienteId),medicoId:Number(d.medicoId),data:d.data,descricao:d.descricao})});form.reset();feedback(root,"Histórico salvo no banco de dados.");items=await api("/api/historicos");draw()}catch(err){feedback(root,err.message,true)}});filter.addEventListener("input",draw);load();
}
function renderUsuariosAPI(root){
 root.innerHTML='<div class="module-toolbar"><div><h2>Novo usuário</h2><p class="muted">Cadastro restrito ao perfil administrador. Senhas são armazenadas com BCrypt.</p></div><span id="user-count" class="module-count"></span></div><form id="user-form" class="module-form"><div class="module-fields"><div class="field"><label>Nome *</label><input name="nome" maxlength="120" required></div><div class="field"><label>E-mail *</label><input name="email" type="email" maxlength="150" required></div><div class="field"><label>Senha inicial *</label><input name="senha" type="password" minlength="10" maxlength="100" autocomplete="new-password" required></div><div class="field"><label>Perfil *</label><select name="perfil" required><option value="">Selecione</option><option value="administrador">Administrador</option><option value="medico">Médico</option><option value="recepcionista">Recepcionista</option><option value="farmaceutico">Farmacêutico</option><option value="tecnico">Técnico</option></select></div></div><div class="form-actions"><button class="button button-primary" type="submit">Cadastrar usuário</button></div><p class="form-feedback" role="status"></p></form><div class="module-list-head"><h2>Usuários cadastrados</h2></div><div class="table-wrap"><table><thead><tr><th>ID</th><th>Nome</th><th>E-mail</th><th>Perfil</th><th>Cadastro</th></tr></thead><tbody id="user-rows"></tbody></table></div>';
 const form=root.querySelector("#user-form");
 async function load(){try{const users=await api("/api/usuarios");root.querySelector("#user-count").textContent=users.length+" usuário(s)";root.querySelector("#user-rows").innerHTML=users.length?users.map(x=>'<tr><td>#'+esc(x.id)+'</td><td>'+esc(x.nome)+'</td><td>'+esc(x.email)+'</td><td>'+esc(x.perfil)+'</td><td>'+esc(x.criadoEm?new Date(x.criadoEm).toLocaleDateString("pt-BR"):"—")+'</td></tr>').join(""):'<tr><td colspan="5" class="empty-state">Nenhum usuário.</td></tr>'}catch(e){feedback(root,e.message,true)}}
 form.addEventListener("submit",async e=>{e.preventDefault();const d=Object.fromEntries(new FormData(form));try{await api("/api/usuarios",{method:"POST",headers:{"Content-Type":"application/json"},body:JSON.stringify(d)});form.reset();feedback(root,"Usuário cadastrado com senha protegida.");await load()}catch(err){feedback(root,err.message,true)}});load();
}
function renderReportsAPI(root){
 root.innerHTML='<div class="module-toolbar"><div><h2>Indicadores do sistema</h2><p class="muted">Dados consolidados diretamente do banco de dados.</p></div></div><div id="report-grid" class="report-grid"></div><form id="report-form" class="module-form"><h2>Registrar relatório</h2><div class="module-fields"><div class="field"><label>Tipo *</label><select name="tipo" required><option value="desempenho">Desempenho</option><option value="atividades">Atividades</option></select></div><div class="field field-span-2"><label>Descrição</label><textarea name="descricao" rows="2" maxlength="10000"></textarea></div></div><div class="form-actions"><button class="button button-primary">Registrar relatório</button><button class="button button-quiet" type="button" id="print-report">Imprimir / salvar em PDF</button></div><p class="form-feedback" role="status"></p></form><div class="module-list-head"><h2>Relatórios registrados</h2></div><div class="table-wrap"><table><thead><tr><th>ID</th><th>Tipo</th><th>Descrição</th><th>Responsável</th><th>Data</th></tr></thead><tbody id="report-rows"></tbody></table></div>';
 const form=root.querySelector("#report-form");
 async function load(){try{const [summary,reports]=await Promise.all([api("/api/relatorios/resumo"),api("/api/relatorios")]);const labels={pacientes:"Pacientes",consultas:"Consultas",itensEstoque:"Itens em estoque",estoqueBaixo:"Estoque baixo",historicos:"Históricos médicos",usuarios:"Usuários"};root.querySelector("#report-grid").innerHTML=Object.entries(labels).map(([k,l])=>'<article class="stat-card"><span class="stat-label">'+l+'</span><strong>'+esc(summary[k])+'</strong></article>').join("");root.querySelector("#report-rows").innerHTML=reports.length?reports.map(x=>'<tr><td>#'+esc(x.id)+'</td><td>'+esc(x.tipo)+'</td><td>'+esc(x.descricao)+'</td><td>'+esc(x.responsavel)+'</td><td>'+esc(String(x.data).slice(0,10))+'</td></tr>').join(""):'<tr><td colspan="5" class="empty-state">Nenhum relatório registrado.</td></tr>'}catch(e){feedback(root,e.message,true)}}
 form.addEventListener("submit",async e=>{e.preventDefault();const d=Object.fromEntries(new FormData(form));try{await api("/api/relatorios",{method:"POST",headers:{"Content-Type":"application/json"},body:JSON.stringify(d)});form.reset();feedback(root,"Relatório registrado com os indicadores atuais.");await load()}catch(err){feedback(root,err.message,true)}});root.querySelector("#print-report").addEventListener("click",()=>window.print());load();
}
function renderBackupsAPI(root){
 root.innerHTML='<div class="backup-panel"><h2>Backup do banco de dados</h2><p class="muted">A cópia SQL é gerada no servidor e registrada no banco. O diretório precisa ter permissão de escrita e deve ser protegido por conter dados pessoais.</p><div class="form-actions"><button class="button button-primary" id="create-backup" type="button">Gerar backup agora</button></div><p class="form-feedback" role="status"></p><h2>Histórico de backups</h2><div class="table-wrap"><table><thead><tr><th>ID</th><th>Arquivo no servidor</th><th>Responsável</th><th>Data</th></tr></thead><tbody id="backup-rows"></tbody></table></div></div>';
 async function load(){try{const items=await api("/api/backups");root.querySelector("#backup-rows").innerHTML=items.length?items.map(x=>'<tr><td>#'+esc(x.id)+'</td><td>'+esc(x.arquivo)+'</td><td>'+esc(x.responsavel)+'</td><td>'+esc(new Date(x.data).toLocaleString("pt-BR"))+'</td></tr>').join(""):'<tr><td colspan="4" class="empty-state">Nenhum backup registrado.</td></tr>'}catch(e){feedback(root,e.message,true)}}
 root.querySelector("#create-backup").addEventListener("click",async e=>{const b=e.currentTarget;b.disabled=true;feedback(root,"Gerando cópia SQL no servidor...");try{const result=await api("/api/backups",{method:"POST"});feedback(root,result.mensagem+" Arquivo: "+result.arquivo);await load()}catch(err){feedback(root,err.message,true)}finally{b.disabled=false}});load();
}
document.addEventListener("DOMContentLoaded", async () => {
  try {
    const resposta = await fetch("/api/auth/me", { credentials: "same-origin" });
    if (!resposta.ok) {
      window.location.replace("../");
      return;
    }
    init();
  } catch (erro) {
    window.location.replace("../");
  }
});
})();