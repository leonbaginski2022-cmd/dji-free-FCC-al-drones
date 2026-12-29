const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const vm = require('node:vm');
const html = fs.readFileSync(__dirname + '/Test-USB.html','utf8');
const code = html.split('<script>')[1].split('</script>')[0];
function fixture(usb, native) {
  function element() {return {dataset:{},children:[],textContent:'',value:'',
    replaceChildren(){this.children=[]},append(x){this.children.push(x)},scrollIntoView(){}}}
  const els = Object.fromEntries([...html.matchAll(/ id="(\w+)"/g)].map(m=>[m[1],element()]));
  const document = {getElementById:id=>els[id],createElement:element};
  const navigator = {usb,clipboard:{writeText:s=>els.clip=s}};
  vm.runInNewContext(code,{document,navigator,window:{UsbReader:native,isSecureContext:true}});
  return els;
}
test('WebUSB: only VID and PID, correct padding, copy and disconnect',async()=>{
  let detach;
  const device={vendorId:0xA,productId:0xABCD,get serialNumber(){throw Error('serial read')}};
  const els=fixture({requestDevice:async()=>device,addEventListener:(type,fn)=>detach=fn});
  await els.scan.onclick();
  assert.match(els.report.textContent,/000A   PID: ABCD/);
  els.model.value='Mini 3';els.model.oninput();
  await els.copy.onclick();
  assert.match(els.clip,/Mini 3/);
  detach({device});assert.match(els.status.textContent,/odłączone/);
  els.clear.onclick();assert.equal(els.report.textContent,'');
});
test('Manual input is validated and labelled separately',()=>{
  const els=fixture();assert.ok(els.scan.hidden);
  els.vid.value='123Z';els.pid.value='0001';els.manual.onclick();
  assert.ok(els.manualMsg.textContent);assert.equal(els.report.textContent,'');
  els.vid.value='abcd';els.manual.onclick();
  assert.match(els.report.textContent,/wpis ręczny/);assert.match(els.report.textContent,/ABCD/);
});
test('Android: accessory and host are distinct',async()=>{
  const els=fixture(null,{scan:()=>JSON.stringify([{title:'A',kind:'AOA'},{title:'B',kind:'host',ids:'VID: 0001   PID: 00AB'}])});
  await els.scan.onclick();els.options.children[0].onclick();
  assert.match(els.report.textContent,/niedostępne/);
  await els.scan.onclick();els.options.children[1].onclick();
  assert.match(els.report.textContent,/00AB/);assert.doesNotMatch(els.report.textContent,/AOA/);
});
test('Cancel and denial do not report connected status',async()=>{
  for(const name of ['NotFoundError','SecurityError']){
    const els=fixture({requestDevice:async()=>{throw {name}},addEventListener(){}});
    await els.scan.onclick();
    assert.ok(els.result.hidden);assert.ok(els.status.textContent);assert.equal(els.scan.disabled,false);
  }
});
test('No attached Android device',async()=>{
  const els=fixture(null,{scan:()=>'[]'});
  await els.scan.onclick();assert.ok(els.help.open);assert.ok(els.result.hidden);
});
