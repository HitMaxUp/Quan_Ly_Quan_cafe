const pptxgen = require("pptxgenjs");
const sharp = require("sharp");

const OUT = "reports/BrewMaster_Presentation.pptx";

const slides = [
  {
    title: "Project Introduction",
    subtitle: "BrewMaster Cafe Management System is a Java Desktop POS product for coffee shop operations.",
    bullets: ["Native JavaFX desktop client", "Backend business logic over TCP Socket", "PostgreSQL and server deployed with Docker"],
    visual: "pos",
  },
  {
    title: "Real Business Problem",
    subtitle: "Coffee shops need fast order entry, accurate payment, and operational visibility.",
    bullets: ["Manual order taking causes mistakes", "Generic CRUD screens do not feel like a POS", "Revenue and inventory should update immediately"],
    visual: "problem",
  },
  {
    title: "System Goals",
    subtitle: "Deliver a realistic university-level POS MVP with commercial product behavior.",
    bullets: ["Staff can sell through a focused POS screen", "Admin can manage menu, inventory, and employees", "Security, logging, CSV, and reporting are included"],
    visual: "goals",
  },
  {
    title: "Technology Stack",
    subtitle: "The stack follows the required Java Desktop Client/Server architecture.",
    bullets: ["Java 21, Maven Multi Module, JavaFX", "TCP Socket, ExecutorService ThreadPool", "JDBC DAO, Service Layer, PostgreSQL Docker", "BCrypt, AES, CSV, Logback"],
    visual: "stack",
  },
  {
    title: "System Architecture",
    subtitle: "The client and database are separated by a dedicated TCP socket server.",
    bullets: ["JavaFX Client never connects directly to DB", "Requests are sent through TCP Socket", "Handler -> Service -> DAO -> PostgreSQL", "Backend runs inside Docker"],
    visual: "architecture",
  },
  {
    title: "Database Design",
    subtitle: "The relational schema supports POS sales, management, inventory, and audit history.",
    bullets: ["users, employees, menu_items", "orders, order_items, payments", "ingredients, inventory_logs, audit_logs", "Readable codes: CF01, TEA01, MT01, TB001"],
    visual: "database",
  },
  {
    title: "Core Features",
    subtitle: "Features are separated clearly between Admin and Staff roles.",
    bullets: ["Staff: POS, checkout, pending orders, profile", "Admin: dashboard, menu, inventory, employees", "CSV import/export and invoice history"],
    visual: "roles",
  },
  {
    title: "Demo Flow",
    subtitle: "The main demo follows a cashier counter sales workflow.",
    bullets: ["Log in as staff", "Search menu items and add them to cart", "Confirm the order and enter received cash", "Checkout, generate order code, complete the order"],
    visual: "demo",
  },
  {
    title: "Security & Control",
    subtitle: "Critical operations are validated on the server side.",
    bullets: ["BCrypt password hashing", "AES for employee phone/email", "Session token and role permissions", "Prevent Admin self-lock and self-demotion"],
    visual: "security",
  },
  {
    title: "Conclusion",
    subtitle: "BrewMaster completes a Java Desktop POS model with Client/Server architecture.",
    bullets: ["Covers POS, dashboard, inventory, employees, CSV", "Docker backend is easy to set up and test on Windows", "Future work: receipt printing, discounts, advanced reports"],
    visual: "roadmap",
  },
];

const pptx = new pptxgen();
pptx.layout = "LAYOUT_WIDE";
pptx.author = "BrewMaster Team";
pptx.company = "BrewMaster Cafe Management System";
pptx.subject = "Java Desktop POS Project Report";
pptx.title = "BrewMaster Cafe POS - Project Report";
pptx.lang = "en-US";
pptx.theme = { headFontFace: "Arial", bodyFontFace: "Arial", lang: "en-US" };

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
  red: "B42318",
};

function esc(text) {
  return String(text)
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;")
    .replaceAll('"', "&quot;");
}

function svgText(text, x, y, size = 28, color = C.text, weight = 700, anchor = "start") {
  return `<text x="${x}" y="${y}" font-family="Arial, sans-serif" font-size="${size}" font-weight="${weight}" fill="#${color}" text-anchor="${anchor}">${esc(text)}</text>`;
}

function svgPill(text, x, y, w, h, fill = C.card, color = C.text) {
  return `<rect x="${x}" y="${y}" width="${w}" height="${h}" rx="18" fill="#${fill}" stroke="#${C.border}" stroke-width="2"/>
  ${svgText(text, x + w / 2, y + h / 2 + 9, 24, color, 700, "middle")}`;
}

function svgPillSmall(text, x, y, w, h, fill = C.card, color = C.text) {
  return `<rect x="${x}" y="${y}" width="${w}" height="${h}" rx="16" fill="#${fill}" stroke="#${C.border}" stroke-width="2"/>
  ${svgText(text, x + w / 2, y + h / 2 + 7, 18, color, 700, "middle")}`;
}

function arrow(x1, y1, x2, y2, color = C.brown2) {
  return `<line x1="${x1}" y1="${y1}" x2="${x2}" y2="${y2}" stroke="#${color}" stroke-width="6" stroke-linecap="round" marker-end="url(#arrow)"/>`;
}

function wrapSvg(inner, bg = "FFF9F1") {
  return `<svg xmlns="http://www.w3.org/2000/svg" width="900" height="540" viewBox="0 0 900 540">
    <defs>
      <marker id="arrow" markerWidth="10" markerHeight="10" refX="8" refY="3" orient="auto" markerUnits="strokeWidth">
        <path d="M0,0 L0,6 L9,3 z" fill="#${C.brown2}"/>
      </marker>
      <filter id="shadow" x="-20%" y="-20%" width="140%" height="140%">
        <feDropShadow dx="0" dy="8" stdDeviation="8" flood-color="#000000" flood-opacity="0.16"/>
      </filter>
    </defs>
    <rect width="900" height="540" rx="30" fill="#${bg}"/>
    ${inner}
  </svg>`;
}

async function svgToData(svg) {
  const png = await sharp(Buffer.from(svg)).png().toBuffer();
  return `data:image/png;base64,${png.toString("base64")}`;
}

function visualSvg(type) {
  if (type === "pos") {
    return wrapSvg(`
      <rect x="55" y="50" width="790" height="440" rx="24" fill="#F6F2EC" stroke="#${C.border}" stroke-width="4" filter="url(#shadow)"/>
      <rect x="55" y="50" width="165" height="440" rx="24" fill="#${C.dark}"/>
      ${svgText("BrewMaster", 78, 98, 24, "F8EFE3", 800)}
      ${svgText("POS Sales", 80, 135, 18, "E6D5C3", 500)}
      ${svgPillSmall("Dashboard", 75, 178, 132, 42, "EFE5DA")}
      ${svgPillSmall("POS", 75, 232, 132, 42, C.brown2, "FFFFFF")}
      ${svgPillSmall("Inventory", 75, 286, 132, 42, "EFE5DA")}
      ${svgText("Menu Items", 255, 105, 28, C.text, 800)}
      <rect x="255" y="135" width="330" height="40" rx="12" fill="#FFFFFF" stroke="#${C.border}" stroke-width="2"/>
      ${svgText("Search code, item, or category", 275, 162, 18, "A99A8E", 400)}
      ${["CF01 Iced Black Coffee", "CF02 Iced Milk Coffee", "TEA01 Peach Orange Tea", "MT01 Oolong Milk Tea"].map((t, i) =>
        `<rect x="255" y="${205 + i * 52}" width="350" height="38" rx="8" fill="#FFFFFF" stroke="#EEE5DC"/>
         ${svgText(t, 270, 230 + i * 52, 17, C.text, 600)}
         <rect x="515" y="${212 + i * 52}" width="70" height="24" rx="8" fill="#${C.brown2}"/>
         ${svgText("Add", 550, 230 + i * 52, 14, "FFFFFF", 700, "middle")}`
      ).join("")}
      <rect x="625" y="118" width="190" height="245" rx="18" fill="#FFFFFF" stroke="#${C.border}" stroke-width="2"/>
      ${svgText("Cart", 650, 158, 24, C.text, 800)}
      ${svgText("3 items", 650, 210, 20, C.muted, 600)}
      ${svgText("116,000 VND", 650, 255, 28, C.text, 900)}
      <rect x="650" y="300" width="140" height="42" rx="10" fill="#${C.brown2}"/>
      ${svgText("Confirm", 720, 328, 18, "FFFFFF", 800, "middle")}
    `);
  }
  if (type === "problem") {
    return wrapSvg(`
      ${svgText("From Manual Work to POS", 450, 65, 34, C.text, 900, "middle")}
      <rect x="80" y="125" width="300" height="300" rx="24" fill="#FFFFFF" stroke="#${C.border}" stroke-width="3"/>
      <rect x="520" y="125" width="300" height="300" rx="24" fill="#FFFFFF" stroke="#${C.border}" stroke-width="3"/>
      ${svgText("Manual", 230, 180, 28, C.red, 900, "middle")}
      ${svgText("Order mistakes", 230, 240, 24, C.muted, 700, "middle")}
      ${svgText("Slow checkout", 230, 290, 24, C.muted, 700, "middle")}
      ${svgText("Weak stock tracking", 230, 340, 24, C.muted, 700, "middle")}
      ${svgText("BrewMaster POS", 670, 180, 28, C.green, 900, "middle")}
      ${svgText("Fast ordering", 670, 240, 24, C.muted, 700, "middle")}
      ${svgText("Automatic totals", 670, 290, 24, C.muted, 700, "middle")}
      ${svgText("Dashboard & inventory", 670, 340, 24, C.muted, 700, "middle")}
      ${arrow(395, 275, 500, 275)}
    `);
  }
  if (type === "goals") {
    return wrapSvg(`
      ${svgText("Project Goals", 450, 72, 34, C.text, 900, "middle")}
      <polygon points="450,120 150,430 750,430" fill="#FFF3E5" stroke="#${C.border}" stroke-width="4"/>
      ${svgPill("Practical POS", 330, 155, 240, 55, C.brown2, "FFFFFF")}
      ${svgPill("Required Client/Server", 190, 310, 285, 55, "FFFFFF")}
      ${svgPill("Easy demo & setup", 500, 310, 230, 55, "FFFFFF")}
      ${svgText("No Spring Boot / REST / Web", 450, 465, 24, C.muted, 700, "middle")}
    `);
  }
  if (type === "stack") {
    const tech = ["Java 21", "JavaFX", "Maven", "TCP Socket", "ThreadPool", "JDBC DAO", "PostgreSQL", "Docker", "BCrypt", "AES", "CSV", "Logback"];
    return wrapSvg(`
      ${svgText("Tech Stack", 450, 58, 34, C.text, 900, "middle")}
      ${tech.map((t, i) => {
        const col = i % 4, row = Math.floor(i / 4);
        return `${svgPill(t, 95 + col * 180, 115 + row * 105, 150, 62, i % 3 === 0 ? C.brown2 : "FFFFFF", i % 3 === 0 ? "FFFFFF" : C.text)}`;
      }).join("")}
      ${svgText("Desktop POS - TCP Client/Server - Docker Backend", 450, 475, 24, C.muted, 700, "middle")}
    `);
  }
  if (type === "architecture") {
    return wrapSvg(`
      ${svgText("System Architecture", 450, 60, 34, C.text, 900, "middle")}
      ${svgPill("JavaFX Client", 50, 220, 170, 70, "FFFFFF")}
      ${arrow(230, 255, 330, 255)}
      ${svgPill("TCP Socket", 335, 220, 150, 70, C.brown2, "FFFFFF")}
      ${arrow(500, 255, 585, 255)}
      ${svgPill("Server", 595, 120, 190, 55, "FFFFFF")}
      ${svgPill("Handler", 595, 190, 190, 55, "FFFFFF")}
      ${svgPill("Service", 595, 260, 190, 55, "FFFFFF")}
      ${svgPill("JDBC DAO", 595, 330, 190, 55, "FFFFFF")}
      ${arrow(690, 390, 690, 435)}
      ${svgPill("PostgreSQL Docker", 565, 440, 250, 60, C.green, "FFFFFF")}
      ${svgText("Client never connects directly to the database", 450, 420, 22, C.muted, 700, "middle")}
    `);
  }
  if (type === "database") {
    const tables = ["users", "employees", "menu_items", "orders", "order_items", "payments", "ingredients", "inventory_logs", "audit_logs"];
    return wrapSvg(`
      ${svgText("Database Schema", 450, 55, 34, C.text, 900, "middle")}
      ${tables.map((t, i) => {
        const col = i % 3, row = Math.floor(i / 3);
        return `<rect x="${95 + col * 245}" y="${110 + row * 105}" width="190" height="62" rx="12" fill="#FFFFFF" stroke="#${C.border}" stroke-width="3"/>
        ${svgText(t, 190 + col * 245, 150 + row * 105, 22, C.text, 800, "middle")}`;
      }).join("")}
      ${arrow(285, 245, 340, 245)}
      ${arrow(530, 245, 585, 245)}
      ${svgText("Readable operational codes: CF01, TEA01, MT01, TB001", 450, 470, 22, C.muted, 700, "middle")}
    `);
  }
  if (type === "roles") {
    return wrapSvg(`
      ${svgText("Role-based Features", 450, 62, 34, C.text, 900, "middle")}
      <rect x="85" y="130" width="330" height="290" rx="26" fill="#FFFFFF" stroke="#${C.border}" stroke-width="3"/>
      <rect x="485" y="130" width="330" height="290" rx="26" fill="#FFFFFF" stroke="#${C.border}" stroke-width="3"/>
      ${svgText("STAFF", 250, 185, 34, C.brown2, 900, "middle")}
      ${["POS Sales", "Checkout", "Pending Orders", "Profile"].map((t, i) => svgText(t, 145, 245 + i * 45, 23, C.text, 700)).join("")}
      ${svgText("ADMIN", 650, 185, 34, C.brown2, 900, "middle")}
      ${["Dashboard", "Menu / Inventory", "Employees", "CSV / Invoices"].map((t, i) => svgText(t, 545, 245 + i * 45, 23, C.text, 700)).join("")}
    `);
  }
  if (type === "demo") {
    const steps = ["Login", "Search", "Cart", "Checkout", "Order Code", "Complete"];
    return wrapSvg(`
      ${svgText("Demo Flow POS", 450, 64, 34, C.text, 900, "middle")}
      ${steps.map((s, i) => {
        const x = 70 + i * 135;
        return `<circle cx="${x}" cy="250" r="42" fill="#${i === 3 ? C.brown2 : C.card}" stroke="#${C.border}" stroke-width="3"/>
        ${svgText(String(i + 1), x, 260, 26, i === 3 ? "FFFFFF" : C.text, 900, "middle")}
        ${svgText(s, x, 330, 22, C.text, 800, "middle")}
        ${i < steps.length - 1 ? arrow(x + 50, 250, x + 92, 250) : ""}`;
      }).join("")}
      ${svgText("Primary demo flow: fast, clear, and aligned with cashier operations", 450, 435, 22, C.muted, 700, "middle")}
    `);
  }
  if (type === "security") {
    return wrapSvg(`
      ${svgText("Security & Control", 450, 62, 34, C.text, 900, "middle")}
      <path d="M450 110 L650 185 L610 390 Q450 470 290 390 L250 185 Z" fill="#FFF3E5" stroke="#${C.brown2}" stroke-width="6"/>
      ${svgText("SECURE", 450, 240, 42, C.brown2, 900, "middle")}
      ${svgText("BCrypt", 195, 170, 24, C.text, 800, "middle")}
      ${svgText("AES", 705, 170, 24, C.text, 800, "middle")}
      ${svgText("Session Token", 185, 385, 24, C.text, 800, "middle")}
      ${svgText("Role Permission", 715, 385, 24, C.text, 800, "middle")}
      ${svgText("Prevent Admin self-lock and self-demotion", 450, 500, 24, C.muted, 800, "middle")}
    `);
  }
  return wrapSvg(`
    ${svgText("Conclusion & Future Work", 450, 65, 34, C.text, 900, "middle")}
    ${svgPillSmall("Completed POS MVP", 70, 145, 245, 70, C.green, "FFFFFF")}
    ${arrow(325, 180, 380, 180)}
    ${svgPillSmall("Client/Server Ready", 390, 145, 220, 70, "FFFFFF")}
    ${arrow(620, 180, 675, 180)}
    ${svgPillSmall("Windows Setup", 685, 145, 180, 70, C.brown2, "FFFFFF")}
    ${["Receipt printing", "Discounts", "Advanced reports", "Automated UI tests"].map((t, i) =>
      svgPillSmall(t, 110 + (i % 2) * 350, 295 + Math.floor(i / 2) * 90, 260, 58, "FFFFFF")
    ).join("")}
  `);
}

function addTitle(slide, title, subtitle, dark) {
  slide.addText(title, {
    x: 0.55, y: 0.38, w: 6.9, h: 0.56,
    margin: 0, fontFace: "Arial", fontSize: 28, bold: true,
    color: dark ? "F8EFE3" : C.text, fit: "shrink",
  });
  slide.addText(subtitle, {
    x: 0.58, y: 1.0, w: 7.2, h: 0.55,
    margin: 0, fontFace: "Arial", fontSize: 13.5,
    color: dark ? "E6D5C3" : C.muted, fit: "shrink",
  });
}

function addNumberBadge(slide, index) {
  slide.addShape(pptx.ShapeType.roundRect, {
    x: 10.35, y: 0.42, w: 1.25, h: 1.12,
    rectRadius: 0.08,
    fill: { color: C.gold },
    line: { color: C.gold },
  });
  slide.addText(String(index).padStart(2, "0"), {
    x: 10.35, y: 0.65, w: 1.25, h: 0.5,
    margin: 0, fontFace: "Arial", fontSize: 26,
    bold: true, align: "center", valign: "mid",
    color: "FFFFFF",
  });
}

function addBulletCards(slide, bullets, dark) {
  bullets.forEach((text, idx) => {
    const y = 1.85 + idx * 0.58;
    slide.addShape(pptx.ShapeType.roundRect, {
      x: 0.62, y, w: 4.85, h: 0.42,
      rectRadius: 0.04,
      fill: { color: dark ? C.dark2 : C.card },
      line: { color: dark ? C.dark2 : C.border, transparency: 15 },
      shadow: { type: "outer", color: "000000", opacity: 0.05, blur: 1, angle: 45, distance: 1 },
    });
    slide.addShape(pptx.ShapeType.ellipse, {
      x: 0.78, y: y + 0.11, w: 0.18, h: 0.18,
      fill: { color: C.brown2 },
      line: { color: C.brown2 },
    });
    slide.addText(text, {
      x: 1.05, y: y + 0.08, w: 4.1, h: 0.24,
      margin: 0, fontFace: "Arial", fontSize: 10.8,
      color: dark ? "F8EFE3" : C.text, fit: "shrink",
    });
  });
}

async function main() {
  for (const [idx, spec] of slides.entries()) {
    const index = idx + 1;
    const dark = index === 1 || index === 10;
    const slide = pptx.addSlide();
    slide.background = { color: dark ? C.dark : C.cream };
    addTitle(slide, spec.title, spec.subtitle, dark);
    addNumberBadge(slide, index);
    addBulletCards(slide, spec.bullets, dark);
    const imageData = await svgToData(visualSvg(spec.visual));
    slide.addImage({ data: imageData, x: 6.1, y: 1.55, w: 6.0, h: 3.6 });
    slide.addText("BrewMaster Cafe Management System", {
      x: 0.58, y: 6.95, w: 4.4, h: 0.2,
      margin: 0, fontFace: "Arial", fontSize: 8.5,
      color: dark ? "BFA890" : C.muted,
    });
  }
  await pptx.writeFile({ fileName: OUT });
}

main();
