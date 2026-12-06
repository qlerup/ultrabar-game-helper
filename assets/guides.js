function roomKey(color, id, site, district, room, price, safes, cabinets) {
  return {
    id, color, district, price, name: site, location: district + " · ≈ $" + price, room,
    equipment: [[String(safes), safes === 1 ? "Mini Drill" : "Mini Drills"], ["1", "USB Hacking Tool", "Optional"]],
    contents: [[String(safes), safes === 1 ? "Large safe" : "Large safes"], [String(cabinets), "Cabinets"], ["1", "Computer"]]
  };
}
const guides = {
  "rob-run": {
    name: "ROB RUN",
    keys: [
      roomKey("Purple", "gas-left", "Gas Station", "Downtown", "Left hidden room", "2,700", 1, 3),
      roomKey("Purple", "reef", "Reef Hotel", "Sunny Beach", "Locked hotel room", "2,370", 2, 5),
      roomKey("Purple", "gun-east", "Gun Shop", "Downtown", "East shop · locked room", "2,650", 2, 2),
      roomKey("Purple", "pharmacy", "Pharmacy", "Downtown", "Locked pharmacy room", "2,450", 1, 3),
      roomKey("Purple", "store-north", "Convenience Store", "Downtown", "North-east store · locked room", "2,350", 1, 3),
      roomKey("Purple", "store-beach", "Convenience Store", "Sunny Beach", "Beach store · locked room", "2,880", 1, 3)
    ]
  }
};
