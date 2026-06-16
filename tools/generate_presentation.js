const pptxgen = require("pptxgenjs");

const OUT = "reports/BrewMaster_Presentation.pptx";

const slides = [
  ["Giới thiệu đề tài", "BrewMaster Cafe Management System - hệ thống POS quản lý quán cà phê bằng Java Desktop.", ["Ứng dụng JavaFX chạy native", "Backend xử lý nghiệp vụ qua TCP Socket", "PostgreSQL và server chạy bằng Docker"]],
  ["Vấn đề thực tế", "Quán cà phê cần thao tác bán hàng nhanh, chính xác và dễ theo dõi.", ["Ghi order thủ công dễ sai", "CRUD thông thường không giống POS thật", "Doanh thu và tồn kho cần cập nhật ngay"]],
  ["Mục tiêu hệ thống", "Xây dựng một sản phẩm POS vừa đủ cho đồ án nhưng có tính thương mại.", ["Nhân viên bán hàng qua màn hình POS", "Admin quản lý thực đơn, kho, nhân viên", "Có bảo mật, logging, CSV và báo cáo"]],
  ["Công nghệ sử dụng", "Tech stack cố định theo yêu cầu Java Desktop Client/Server.", ["Java 21, Maven Multi Module, JavaFX", "TCP Socket, ExecutorService ThreadPool", "JDBC DAO, Service Layer, PostgreSQL Docker", "BCrypt, AES, CSV, Logback"]],
  ["Kiến trúc hệ thống", "Client và database được tách biệt qua server socket.", ["JavaFX Client không kết nối trực tiếp DB", "Request đi qua TCP Socket", "Handler -> Service -> DAO -> PostgreSQL", "Backend chạy trong Docker"]],
  ["Database Design", "Schema quan hệ phục vụ POS, quản lý và audit.", ["users, employees, menu_items", "orders, order_items, payments", "ingredients, inventory_logs, audit_logs", "Mã rõ ràng: CF01, TEA01, MT01, TB001"]],
  ["Chức năng chính", "Hệ thống chia rõ chức năng theo vai trò Admin và Staff.", ["Staff: POS, thanh toán, đơn chờ món, cá nhân", "Admin: dashboard, thực đơn, kho, nhân viên", "CSV import/export và lịch sử hóa đơn"]],
  ["Demo Flow", "Luồng demo chính bám sát nghiệp vụ bán hàng tại quầy.", ["Đăng nhập staff", "Tìm món và thêm vào giỏ", "Xác nhận đơn và nhập tiền khách đưa", "Thanh toán, sinh mã đơn, hoàn thành đơn"]],
  ["Bảo mật & kiểm soát", "Các thao tác quan trọng được kiểm tra ở server.", ["BCrypt cho mật khẩu", "AES cho phone/email nhân viên", "Session token và role permission", "Chặn Admin tự khóa hoặc hạ quyền chính mình"]],
  ["Kết luận", "BrewMaster hoàn thành mô hình Java Desktop POS theo kiến trúc Client/Server.", ["Đủ luồng POS, dashboard, kho, nhân viên, CSV", "Backend Docker dễ setup/test trên Windows", "Hướng phát triển: in hóa đơn, discount, report nâng cao"]],
];

const pptx = new pptxgen();
pptx.layout = "LAYOUT_WIDE";
pptx.author = "BrewMaster Team";
pptx.company = "BrewMaster Cafe Management System";
pptx.subject = "Báo cáo đồ án Java Desktop POS";
pptx.title = "BrewMaster Cafe POS - Báo cáo đồ án";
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
  slide.addText(index === 10 ? "Đồ án POS" : "TCP + JavaFX", {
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
