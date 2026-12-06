const byId = id => document.getElementById(id);
const picker = byId("games");
for (const [id, guide] of Object.entries(guides)) picker.add(new Option(guide.name, id));
function text(tag, value) {
  const node = document.createElement(tag);
  node.textContent = value;
  return node;
}
function rows(id, values) {
  const list = byId(id);
  list.textContent = "";
  for (const [count, label, hint] of values) {
    const row = document.createElement("li");
    row.append(text("b", count), text("span", label));
    if (hint) row.append(text("em", hint));
    list.append(row);
  }
}
function render() {
  const [gameId, keyId] = location.hash.slice(1).split("/");
  picker.value = Object.prototype.hasOwnProperty.call(guides, gameId) ? gameId : Object.keys(guides)[0];
  const guide = guides[picker.value];
  const key = guide.keys.find(k => k.id === keyId);
  byId("detail").hidden = !key;
  byId("library").hidden = !!key;
  if (key) {
    byId("where").textContent = key.name + " · " + key.location;
    byId("room").textContent = key.room;
    rows("tools", key.equipment);
    rows("loot", key.contents);
  } else {
    const list = byId("keys");
    list.textContent = "";
    for (const item of guide.keys) {
      const button = document.createElement("button");
      button.className = "key";
      button.append(text("strong", item.name), text("span", item.room), text("small", item.location));
      button.onclick = () => { location.hash = picker.value + "/" + item.id; };
      list.append(button);
    }
  }
  window.scrollTo(0, 0);
}
window.backToKeys = () => {
  if (byId("detail").hidden) return false;
  location.hash = picker.value;
  return true;
};
byId("back").onclick = window.backToKeys;
picker.onchange = () => { location.hash = picker.value; };
window.addEventListener("hashchange", render);
render();
