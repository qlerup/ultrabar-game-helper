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
const atlas = new Image();
atlas.src = "looty_bay.png";
let mapFrame = 0;
function showMap(key) {
  const button = el("map-button");
  button.hidden = !key.pin;
  if (!key.pin) return;
  button.setAttribute("aria-label", "Zoom to " + key.name);
  const canvas = el("map");
  const ctx = canvas.getContext("2d");
  const [x,y] = key.pin;
  let current = 0;
  function paint(progress) {
    current = progress;
    if (!atlas.complete || !atlas.naturalWidth) return;
    const ratio = Math.min(window.devicePixelRatio || 1, 2);
    const width = Math.max(1, Math.round(canvas.clientWidth * ratio));
    const height = Math.max(1, Math.round(canvas.clientHeight * ratio));
    if (canvas.width !== width) canvas.width = width;
    if (canvas.height !== height) canvas.height = height;
    const side = Math.min(width, height);
    const size = Math.max(width,height) * (1 + 3 * progress);
    const offset = (span, pin) => Math.min(0, Math.max(span-size,
      (span-size)/2 + progress*(0.5-pin)*size));
    const left=offset(width,x), top=offset(height,y);
    ctx.drawImage(atlas,left,top,size,size);
    ctx.beginPath();
    ctx.arc(left+x*size,top+y*size,side*0.026,0,2*Math.PI);
    ctx.fillStyle="#ffd477"; ctx.fill();
    ctx.strokeStyle="#322414"; ctx.lineWidth=side*0.012; ctx.stroke();
  }
  paint(0);
  atlas.onload = window.onresize = () => paint(current);
  button.onclick = () => {
    cancelAnimationFrame(mapFrame);
    document.body.classList.add("wide");
    const start = performance.now();
    function draw(now) {
      const t = Math.max(0,Math.min(1,(now-start)/6400));
      paint((1-Math.cos(Math.PI*t))/2);
      if (t<1) mapFrame=requestAnimationFrame(draw);
    }
    mapFrame=requestAnimationFrame(draw);
  };
}
function render() {
  cancelAnimationFrame(mapFrame);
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
  window.onresize = atlas.onload = null;
  document.body.classList.remove("wide");
  document.body.classList.toggle("mapped", Boolean(key && key.pin));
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
    for (const [value,label] of key.metrics) {
      const metric = node("div", "");
      metric.className = "metric";
      metric.append(node("b", value),node("span", label));
      el("metrics").append(metric);
    }
    el("extras").textContent = key.note;
    showMap(key);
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
