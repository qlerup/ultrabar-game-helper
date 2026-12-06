// Generate the native panel from the same curated key data as the offline guide.
const fs = require("node:fs");
const vm = require("node:vm");
const games = vm.runInNewContext(fs.readFileSync("assets/guides.js","utf8")+";guides");
const pages = {};
function page(id,title) {return pages[id] = {title,cards:[]};}
function link(parent,label,detail,next) {parent.cards.push({label,detail,next});}
function groups(items,field) {
  const result=new Map();
  for(const item of items) {
    if(!result.has(item[field])) result.set(item[field],[]);
    result.get(item[field]).push(item);
  }
  return result;
}
const count = n => n+" "+(n===1?"key":"keys");
const guide=games["rob-run"];
const home=page("home",guide.name+"  /  Key colors");
for(const [color,keys] of groups(guide.keys,"color")) {
  const colors=page(color,color+" keys");
  link(home,color,count(keys.length),color);
  for(const [district,area] of groups(keys,"district")) {
    const districtId=color+"/"+district;
    const locations=page(districtId,district);
    link(colors,district,count(area.length),districtId);
    for(const [site,local] of groups(area,"name")) {
      const siteId=districtId+"/"+site;
      const rooms=local.length===1 ? locations : page(siteId,site);
      if(rooms!==locations) link(locations,site,count(local.length),siteId);
      for(const key of local) {
        link(rooms,rooms===locations?site:key.room,rooms===locations?key.room:site,key.id);
        const info=page(key.id,site+"  /  "+key.room);
        info.cards=[key.equipment[0],...key.contents.slice(0,2)].map(([label,detail])=>({label,detail}));
        info.note="1 computer   ·   Optional: 1 USB Hacking Tool   ·   Key value ≈ $"+key.price;
      }
    }
  }
}
process.stdout.write(JSON.stringify({api:1,pages}));
