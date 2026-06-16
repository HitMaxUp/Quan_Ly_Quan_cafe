const pptxgen = require("pptxgenjs");

const OUT = "reports/BrewMaster_Presentation.pptx";

const slides = [
  ["Problem", "Small cafes need fast order entry and reliable operational data.", ["Manual selling slows service", "Generic CRUD apps do not feel like POS", "Revenue and stock need immediate updates"]],
  ["Solution", "BrewMaster provides a desktop POS-centered cafe system.", ["JavaFX client for cashier workflows", "TCP socket server for business logic", "PostgreSQL backend in Docker"]],
  ["Product Overview", "The product is built around the cafe counter workflow.", ["Login by role", "Search menu items", "Build cart", "Confirm cash payment", "Track pending drinks"]],
  ["Architecture", "Client and database are separated by a socket server.", ["JavaFX native client", "Shared DTO contracts", "ExecutorService TCP server", "Service layer + JDBC DAO", "Dockerized PostgreSQL"]],
  ["Database", "Relational schema supports POS, management, and audit data.", ["users and encrypted employees", "coded menu_items and cafe_tables", "orders, order_items, payments", "ingredients and inventory_logs", "audit_logs"]],
  ["Security", "Server-side security protects every business operation.", ["BCrypt password verification", "Session token validation", "Role-based permission checks", "AES for employee phone/email", "Self-lock prevention"]],
  ["Demo Flow", "A staff member can complete the main cafe order cycle.", ["Login as staff", "Search and add drinks", "Confirm order summary", "Enter customer cash", "Complete pending order"]],
  ["Dashboard", "Dashboard turns POS actions into operational visibility.", ["Revenue today", "Orders today", "Active tables", "Low stock alerts", "Best-selling item list"]],
  ["Packaging", "The project is prepared for Windows testing.", ["Docker backend scripts", "JavaFX build/run batch files", "Database reset script", "CSV sample templates", "README setup checklist"]],
  ["Future Improvements", "Next iterations can strengthen reporting and operations.", ["Receipt printing", "Discounts and promotions", "Supplier purchase orders", "Advanced report filters", "Automated UI tests"]],
];

const pptx = new pptxgen();
pptx.layout = "LAYOUT_WIDE";
pptx.author = "BrewMaster Team";
pptx.company = "BrewMaster Cafe Management System";
pptx.subject = "University Java Desktop POS Project";
pptx.title = "BrewMaster Cafe POS Presentation";
pptx.lang = "vi-VN";
pptx.theme = {
  headFontFace: "Arial",
  bodyFontFace: "Arial",
  lang: "vi-VN",
};

const C = {
  dark: "2D2018",
  dark2: "3A291F",
  cream: "F6F2EC",
  card: "FFFFFF",
  border: "EADFD3",
  brown: "8F4D2E",
  brown2: "A5542F",
  gold: "D99B5F",
  text: "2D2018",
  muted: "67594D",
  green: "137333",
};

function addTitle(slide, title, subtitle, dark) {
  slide.addText(title, {
    x: 0.55, y: 0.42, w: 6.9, h: 0.56,
    margin: 0, fontFace: "Arial", fontSize: 30, bold: true,
    color: dark ? "F8EFE3" : C.text, breakLine: false,
    fit: "shrink",
  });
  slide.addText(subtitle, {
    x: 0.58, y: 1.08, w: 7.0, h: 0.55,
    margin: 0, fontFace: "Arial", fontSize: 14,
    color: dark ? "E6D5C3" : C.muted, fit: "shrink",
  });
}

function addNumberBadge(slide, index) {
  slide.addShape(pptx.ShapeType.roundRect, {
    x: 10.05, y: 0.45, w: 1.45, h: 1.35,
    rectRadius: 0.08,
    fill: { color: C.gold },
    line: { color: C.gold },
  });
  slide.addText(String(index).padStart(2, "0"), {
    x: 10.05, y: 0.73, w: 1.45, h: 0.52,
    margin: 0, fontFace: "Arial", fontSize: 30,
    bold: true, align: "center", valign: "mid",
    color: "FFFFFF",
  });
}

function addBulletCards(slide, bullets, dark) {
  bullets.forEach((text, idx) => {
    const y = 2.02 + idx * 0.76;
    slide.addShape(pptx.ShapeType.roundRect, {
      x: 0.72, y, w: 6.35, h: 0.5,
      rectRadius: 0.05,
      fill: { color: dark ? C.dark2 : C.card },
      line: { color: dark ? C.dark2 : C.border, transparency: 15 },
      shadow: { type: "outer", color: "000000", opacity: dark ? 0.08 : 0.06, blur: 1, angle: 45, distance: 1 },
    });
    slide.addShape(pptx.ShapeType.ellipse, {
      x: 0.9, y: y + 0.13, w: 0.22, h: 0.22,
      fill: { color: C.brown2 },
      line: { color: C.brown2 },
    });
    slide.addText(text, {
      x: 1.22, y: y + 0.09, w: 5.55, h: 0.28,
      margin: 0, fontFace: "Arial", fontSize: 12.5,
      color: dark ? "F8EFE3" : C.text, fit: "shrink",
    });
  });
}

function addVisualPanel(slide, dark, index) {
  slide.addShape(pptx.ShapeType.roundRect, {
    x: 8.02, y: 2.18, w: 3.55, h: 2.02,
    rectRadius: 0.08,
    fill: { color: dark ? "4A3528" : "FFF9F1" },
    line: { color: dark ? "4A3528" : C.border },
  });
  slide.addText("BrewMaster", {
    x: 8.35, y: 2.45, w: 2.85, h: 0.38,
    margin: 0, fontFace: "Arial", fontSize: 18,
    bold: true, color: dark ? "F8EFE3" : C.text,
    align: "center",
  });
  slide.addText("Cafe POS", {
    x: 8.35, y: 2.94, w: 2.85, h: 0.3,
    margin: 0, fontFace: "Arial", fontSize: 11,
    color: dark ? "E6D5C3" : C.muted,
    align: "center",
  });
  slide.addShape(pptx.ShapeType.rect, {
    x: 8.46, y: 3.48, w: 2.62, h: 0.18,
    fill: { color: C.brown2 },
    line: { color: C.brown2 },
  });
  slide.addText(index === 9 ? "Windows Ready" : "TCP + JavaFX", {
    x: 8.52, y: 3.73, w: 2.5, h: 0.28,
    margin: 0, fontFace: "Arial", fontSize: 10.5,
    bold: true, color: dark ? "F8EFE3" : C.text,
    align: "center",
  });
}

slides.forEach(([title, subtitle, bullets], idx) => {
  const index = idx + 1;
  const dark = index === 1 || index === 10;
  const slide = pptx.addSlide();
  slide.background = { color: dark ? C.dark : C.cream };
  addTitle(slide, title, subtitle, dark);
  addNumberBadge(slide, index);
  addBulletCards(slide, bullets, dark);
  addVisualPanel(slide, dark, index);
  slide.addText("BrewMaster Cafe Management System", {
    x: 0.58, y: 6.95, w: 4.4, h: 0.2,
    margin: 0, fontFace: "Arial", fontSize: 8.5,
    color: dark ? "BFA890" : C.muted,
  });
});

pptx.writeFile({ fileName: OUT });
