const el = id => document.getElementById(id);
const picker = el("games");
for (const [id, guide] of Object.entries(guides)) picker.add(new Option(guide.name, id));
picker.disabled = picker.length === 1;
let parent = null;
const route = (...parts) => parts.map(encodeURIComponent).join("/");
function go(parts) { location.hash = route(...parts); }
function node(tag, value) {
  const item = document.createElement(tag);
  item.textContent = value;
  return item;
}
function option(label, hint, parts, color) {
  const button = node("button", "");
  button.className = "option";
  if (color) {
    const icon = node("i", "");
    icon.className = "key-symbol " + color.toLowerCase();
    button.append(icon);
  }
  const lines = node("span", "");
  lines.append(node("strong", label));
  const sub = node("span", hint);
  sub.className = "sub";
  lines.append(sub);
  button.append(lines);
  button.onclick = () => go(parts);
  el("options").append(button);
}
function groups(keys, field) {
  const result = new Map();
  for (const key of keys) {
    if (!result.has(key[field])) result.set(key[field], []);
    result.get(key[field]).push(key);
  }
  return result;
}
const count = keys => keys.length + (keys.length === 1 ? " key" : " keys");
function render() {
  let parts;
  try { parts = location.hash.slice(1).split("/").map(decodeURIComponent); }
  catch (_) { parts = []; }
  const [id, color, district, site, keyId] = parts;
  picker.value = Object.prototype.hasOwnProperty.call(guides,id) ? id : Object.keys(guides)[0];
  const base = [picker.value];
  const keys = guides[picker.value].keys;
  const colors = groups(keys, "color");
  const districts = groups(colors.get(color) || [], "district");
  const sites = groups(districts.get(district) || [], "name");
  const local = sites.get(site) || [];
  const key = local.find(item => item.id === keyId);
  let title = "Choose a key color";
  let trail = [];
  parent = null;
  el("options").textContent = "";
  el("detail").hidden = !key;
  if (key) {
    title = site + " · " + key.room;
    trail = [color, district];
    parent = local.length > 1 ? [...base,color,district,site] : [...base,color,district];
    el("metrics").textContent = "";
    for (const [value,label] of [key.equipment[0], ...key.contents.slice(0,2)]) {
      const metric = node("div", "");
      metric.className = "metric";
      metric.append(node("b", value),node("span", label));
      el("metrics").append(metric);
    }
    el("extras").textContent = "1 computer · Optional: 1 USB Hacking Tool · Key value ≈ $" + key.price;
  } else if (local.length) {
    title = site;
    trail = [color,district];
    parent = [...base,color,district];
    for (const item of local) option(item.room,site,[...parent,site,item.id]);
  } else if (sites.size) {
    title = district;
    trail = [color];
    parent = [...base,color];
    for (const [name,items] of sites) {
      const path = [...base,color,district,name];
      if (items.length === 1) path.push(items[0].id);
      option(name,items.length === 1 ? items[0].room : count(items),path);
    }
  } else if (districts.size) {
    title = color + " keys";
    parent = base;
    for (const [name,items] of districts) option(name,count(items),[...base,color,name]);
  } else {
    for (const [name,items] of colors) option(name,count(items),[...base,name],name);
  }
  el("back").hidden = !parent;
  el("trail").textContent = trail.join(" / ");
  el("title").textContent = title;
  window.scrollTo(0,0);
}
window.backToKeys = () => {
  if (!parent) return false;
  go(parent);
  return true;
};
el("back").onclick = window.backToKeys;
picker.onchange = () => go([picker.value]);
window.addEventListener("hashchange",render);
render();
