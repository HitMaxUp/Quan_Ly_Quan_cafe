const pptxgen = require("pptxgenjs");
const sharp = require("sharp");

const OUT = "reports/BrewMaster_Presentation.pptx";

const slides = [
  {
    title: "Giới thiệu đề tài",
    subtitle: "BrewMaster Cafe Management System - hệ thống POS quản lý quán cà phê bằng Java Desktop.",
    bullets: ["Ứng dụng JavaFX chạy native", "Backend xử lý nghiệp vụ qua TCP Socket", "PostgreSQL và server chạy bằng Docker"],
    visual: "pos",
  },
  {
    title: "Vấn đề thực tế",
    subtitle: "Quán cà phê cần thao tác bán hàng nhanh, chính xác và dễ theo dõi.",
    bullets: ["Ghi order thủ công dễ sai", "CRUD thông thường không giống POS thật", "Doanh thu và tồn kho cần cập nhật ngay"],
    visual: "problem",
  },
  {
    title: "Mục tiêu hệ thống",
    subtitle: "Xây dựng một sản phẩm POS vừa đủ cho đồ án nhưng có tính thương mại.",
    bullets: ["Nhân viên bán hàng qua màn hình POS", "Admin quản lý thực đơn, kho, nhân viên", "Có bảo mật, logging, CSV và báo cáo"],
    visual: "goals",
  },
  {
    title: "Công nghệ sử dụng",
    subtitle: "Tech stack cố định theo yêu cầu Java Desktop Client/Server.",
    bullets: ["Java 21, Maven Multi Module, JavaFX", "TCP Socket, ExecutorService ThreadPool", "JDBC DAO, Service Layer, PostgreSQL Docker", "BCrypt, AES, CSV, Logback"],
    visual: "stack",
  },
  {
    title: "Kiến trúc hệ thống",
    subtitle: "Client và database được tách biệt qua server socket.",
    bullets: ["JavaFX Client không kết nối trực tiếp DB", "Request đi qua TCP Socket", "Handler -> Service -> DAO -> PostgreSQL", "Backend chạy trong Docker"],
    visual: "architecture",
  },
  {
    title: "Database Design",
    subtitle: "Schema quan hệ phục vụ POS, quản lý và audit.",
    bullets: ["users, employees, menu_items", "orders, order_items, payments", "ingredients, inventory_logs, audit_logs", "Mã rõ ràng: CF01, TEA01, MT01, TB001"],
    visual: "database",
  },
  {
    title: "Chức năng chính",
    subtitle: "Hệ thống chia rõ chức năng theo vai trò Admin và Staff.",
    bullets: ["Staff: POS, thanh toán, đơn chờ món, cá nhân", "Admin: dashboard, thực đơn, kho, nhân viên", "CSV import/export và lịch sử hóa đơn"],
    visual: "roles",
  },
  {
    title: "Demo Flow",
    subtitle: "Luồng demo chính bám sát nghiệp vụ bán hàng tại quầy.",
    bullets: ["Đăng nhập staff", "Tìm món và thêm vào giỏ", "Xác nhận đơn và nhập tiền khách đưa", "Thanh toán, sinh mã đơn, hoàn thành đơn"],
    visual: "demo",
  },
  {
    title: "Bảo mật & kiểm soát",
    subtitle: "Các thao tác quan trọng được kiểm tra ở server.",
    bullets: ["BCrypt cho mật khẩu", "AES cho phone/email nhân viên", "Session token và role permission", "Chặn Admin tự khóa hoặc hạ quyền chính mình"],
    visual: "security",
  },
  {
    title: "Kết luận",
    subtitle: "BrewMaster hoàn thành mô hình Java Desktop POS theo kiến trúc Client/Server.",
    bullets: ["Đủ luồng POS, dashboard, kho, nhân viên, CSV", "Backend Docker dễ setup/test trên Windows", "Hướng phát triển: in hóa đơn, discount, report nâng cao"],
    visual: "roadmap",
  },
];

const pptx = new pptxgen();
pptx.layout = "LAYOUT_WIDE";
pptx.author = "BrewMaster Team";
pptx.company = "BrewMaster Cafe Management System";
pptx.subject = "Báo cáo đồ án Java Desktop POS";
pptx.title = "BrewMaster Cafe POS - Báo cáo đồ án";
pptx.lang = "vi-VN";
pptx.theme = { headFontFace: "Arial", bodyFontFace: "Arial", lang: "vi-VN" };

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
      ${svgText("POS bán hàng", 80, 135, 18, "E6D5C3", 500)}
      ${svgPill("Tổng quan", 78, 178, 105, 42, "EFE5DA")}
      ${svgPill("POS", 78, 232, 105, 42, C.brown2, "FFFFFF")}
      ${svgPill("Kho", 78, 286, 105, 42, "EFE5DA")}
      ${svgText("Danh sách món", 255, 105, 28, C.text, 800)}
      <rect x="255" y="135" width="330" height="40" rx="12" fill="#FFFFFF" stroke="#${C.border}" stroke-width="2"/>
      ${svgText("Tìm mã, món hoặc danh mục", 275, 162, 18, "A99A8E", 400)}
      ${["CF01 Cà phê đen đá", "CF02 Cà phê sữa đá", "TEA01 Trà đào cam sả", "MT01 Trà sữa oolong"].map((t, i) =>
        `<rect x="255" y="${205 + i * 52}" width="350" height="38" rx="8" fill="#FFFFFF" stroke="#EEE5DC"/>
         ${svgText(t, 270, 230 + i * 52, 17, C.text, 600)}
         <rect x="515" y="${212 + i * 52}" width="70" height="24" rx="8" fill="#${C.brown2}"/>
         ${svgText("Thêm", 550, 230 + i * 52, 14, "FFFFFF", 700, "middle")}`
      ).join("")}
      <rect x="625" y="118" width="190" height="245" rx="18" fill="#FFFFFF" stroke="#${C.border}" stroke-width="2"/>
      ${svgText("Giỏ hàng", 650, 158, 24, C.text, 800)}
      ${svgText("3 món", 650, 210, 20, C.muted, 600)}
      ${svgText("116,000 đ", 650, 255, 30, C.text, 900)}
      <rect x="650" y="300" width="140" height="42" rx="10" fill="#${C.brown2}"/>
      ${svgText("Xác nhận", 720, 328, 18, "FFFFFF", 800, "middle")}
    `);
  }
  if (type === "problem") {
    return wrapSvg(`
      ${svgText("Từ thủ công đến POS", 450, 65, 34, C.text, 900, "middle")}
      <rect x="80" y="125" width="300" height="300" rx="24" fill="#FFFFFF" stroke="#${C.border}" stroke-width="3"/>
      <rect x="520" y="125" width="300" height="300" rx="24" fill="#FFFFFF" stroke="#${C.border}" stroke-width="3"/>
      ${svgText("Thủ công", 230, 180, 28, C.red, 900, "middle")}
      ${svgText("Sai đơn", 230, 240, 24, C.muted, 700, "middle")}
      ${svgText("Chậm thanh toán", 230, 290, 24, C.muted, 700, "middle")}
      ${svgText("Khó theo dõi kho", 230, 340, 24, C.muted, 700, "middle")}
      ${svgText("BrewMaster POS", 670, 180, 28, C.green, 900, "middle")}
      ${svgText("Tạo đơn nhanh", 670, 240, 24, C.muted, 700, "middle")}
      ${svgText("Tính tiền tự động", 670, 290, 24, C.muted, 700, "middle")}
      ${svgText("Có dashboard/kho", 670, 340, 24, C.muted, 700, "middle")}
      ${arrow(395, 275, 500, 275)}
    `);
  }
  if (type === "goals") {
    return wrapSvg(`
      ${svgText("Mục tiêu đồ án", 450, 72, 34, C.text, 900, "middle")}
      <polygon points="450,120 150,430 750,430" fill="#FFF3E5" stroke="#${C.border}" stroke-width="4"/>
      ${svgPill("POS thực dụng", 330, 155, 240, 55, C.brown2, "FFFFFF")}
      ${svgPill("Client/Server đúng đề", 205, 310, 250, 55, "FFFFFF")}
      ${svgPill("Dễ demo & setup", 485, 310, 220, 55, "FFFFFF")}
      ${svgText("Không Spring Boot / REST / Web", 450, 465, 24, C.muted, 700, "middle")}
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
      ${svgText("Client không kết nối trực tiếp database", 450, 420, 22, C.muted, 700, "middle")}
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
      ${svgText("Dữ liệu có mã rõ ràng: CF01, TEA01, MT01, TB001", 450, 470, 22, C.muted, 700, "middle")}
    `);
  }
  if (type === "roles") {
    return wrapSvg(`
      ${svgText("Role-based Features", 450, 62, 34, C.text, 900, "middle")}
      <rect x="85" y="130" width="330" height="290" rx="26" fill="#FFFFFF" stroke="#${C.border}" stroke-width="3"/>
      <rect x="485" y="130" width="330" height="290" rx="26" fill="#FFFFFF" stroke="#${C.border}" stroke-width="3"/>
      ${svgText("STAFF", 250, 185, 34, C.brown2, 900, "middle")}
      ${["POS bán hàng", "Thanh toán", "Đơn chờ món", "Thông tin cá nhân"].map((t, i) => svgText(t, 145, 245 + i * 45, 23, C.text, 700)).join("")}
      ${svgText("ADMIN", 650, 185, 34, C.brown2, 900, "middle")}
      ${["Dashboard", "Thực đơn / Kho", "Nhân viên", "CSV / Hóa đơn"].map((t, i) => svgText(t, 545, 245 + i * 45, 23, C.text, 700)).join("")}
    `);
  }
  if (type === "demo") {
    const steps = ["Login", "Tìm món", "Giỏ hàng", "Thanh toán", "Mã đơn", "Hoàn thành"];
    return wrapSvg(`
      ${svgText("Demo Flow POS", 450, 64, 34, C.text, 900, "middle")}
      ${steps.map((s, i) => {
        const x = 70 + i * 135;
        return `<circle cx="${x}" cy="250" r="42" fill="#${i === 3 ? C.brown2 : C.card}" stroke="#${C.border}" stroke-width="3"/>
        ${svgText(String(i + 1), x, 260, 26, i === 3 ? "FFFFFF" : C.text, 900, "middle")}
        ${svgText(s, x, 330, 22, C.text, 800, "middle")}
        ${i < steps.length - 1 ? arrow(x + 50, 250, x + 92, 250) : ""}`;
      }).join("")}
      ${svgText("Luồng chính để bảo vệ đồ án: nhanh, rõ, bám nghiệp vụ quầy thu ngân", 450, 435, 22, C.muted, 700, "middle")}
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
      ${svgText("Chặn Admin tự khóa / tự hạ quyền", 450, 500, 24, C.muted, 800, "middle")}
    `);
  }
  return wrapSvg(`
    ${svgText("Kết luận & Hướng phát triển", 450, 65, 34, C.text, 900, "middle")}
    ${svgPillSmall("Hoàn thành POS MVP", 70, 145, 245, 70, C.green, "FFFFFF")}
    ${arrow(325, 180, 380, 180)}
    ${svgPillSmall("Đủ Client/Server", 390, 145, 220, 70, "FFFFFF")}
    ${arrow(620, 180, 675, 180)}
    ${svgPillSmall("Dễ setup Windows", 685, 145, 180, 70, C.brown2, "FFFFFF")}
    ${["In hóa đơn", "Discount/khuyến mãi", "Report nâng cao", "UI test tự động"].map((t, i) =>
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
