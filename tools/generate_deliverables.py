from __future__ import annotations

import html
import zipfile
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
REPORTS = ROOT / "reports"
DOCX_OUT = REPORTS / "BrewMaster_Report.docx"
PPTX_IN = REPORTS / "BrewMaster_Presentation.pptx"

REPORT_IMAGES = [
    (1, "Hình 1. Mockup màn hình POS bán hàng"),
    (5, "Hình 2. Kiến trúc JavaFX Client - TCP Socket - Server - PostgreSQL"),
    (6, "Hình 3. Nhóm bảng dữ liệu chính của hệ thống"),
    (8, "Hình 4. Demo flow bán hàng tại quầy"),
]


def esc(text: object) -> str:
    return html.escape(str(text), quote=True)


REPORT_SECTIONS = [
    (
        "1. Giới thiệu đề tài",
        [
            "BrewMaster Cafe Management System là hệ thống POS quản lý quán cà phê dạng desktop, được xây dựng bằng Java 21.",
            "Sản phẩm tập trung vào nghiệp vụ bán hàng tại quầy: nhân viên tìm món, thêm vào giỏ, xác nhận đơn, nhận tiền, tạo mã đơn và hoàn thành đơn chờ món.",
            "Mục tiêu của đồ án là tạo một ứng dụng Java Desktop có cảm giác như sản phẩm POS thực tế, không chỉ là một ứng dụng CRUD đơn giản.",
        ],
    ),
    (
        "2. Phân tích yêu cầu",
        [
            "Hệ thống có hai nhóm người dùng chính: Admin và Staff. Staff tập trung vào bán hàng POS, thanh toán, đơn chờ món và thông tin cá nhân. Admin quản lý dashboard, thực đơn, kho, nhân viên, hóa đơn và CSV.",
            "Yêu cầu chức năng gồm đăng nhập, phân quyền, quản lý thực đơn, POS bán hàng, thanh toán tiền mặt, đơn chờ món, quản lý kho, quản lý nhân viên, dashboard, CSV import/export, logging và audit.",
            "Yêu cầu phi chức năng gồm giao diện desktop rõ ràng, business logic xử lý ở server, giao dịch an toàn, phân lớp DAO/Service dễ bảo trì, mã hóa dữ liệu nhạy cảm và backend chạy ổn định bằng Docker.",
        ],
    ),
    (
        "3. Kiến trúc hệ thống",
        [
            "Project sử dụng Maven Multi Module gồm shared, server-app và client-app.",
            "JavaFX client chạy native trên máy người dùng và chỉ giao tiếp với server qua TCP Socket. Client không kết nối trực tiếp PostgreSQL.",
            "Server chịu trách nhiệm authentication, phân quyền, xử lý nghiệp vụ, transaction, logging, audit và truy cập database qua JDBC DAO.",
            "TCP server dùng ExecutorService ThreadPool để hỗ trợ nhiều client kết nối đồng thời.",
        ],
    ),
    (
        "4. Thiết kế cơ sở dữ liệu",
        [
            "Schema chính gồm users, employees, menu_items, cafe_tables, orders, order_items, payments, ingredients, menu_item_ingredients, inventory_logs và audit_logs.",
            "Orders và order_items lưu snapshot bán hàng gồm tên món, đơn giá, số lượng và thành tiền để giữ đúng lịch sử giao dịch.",
            "Thực đơn dùng mã dễ đọc như CF, TEA, MT; bàn dùng mã như TB001 để dữ liệu rõ ràng hơn khi demo và quản lý.",
            "Kho được mô hình hóa bằng ingredients và inventory_logs, hỗ trợ cảnh báo tồn thấp và lịch sử nhập/xuất kho.",
            "Database sử dụng foreign key và check constraint để kiểm soát role, trạng thái, giá tiền, số lượng, thanh toán và inventory movement.",
        ],
    ),
    (
        "5. Bảo mật",
        [
            "Mật khẩu được hash bằng BCrypt trước khi lưu database.",
            "Sau khi đăng nhập thành công, server trả session token cho JavaFX client. Các request sau đó phải gửi token để kiểm tra phiên.",
            "Quyền được kiểm tra ở server theo role. Staff không được truy cập các chức năng quản trị như nhân viên hoặc cấu hình dữ liệu nhạy cảm.",
            "Số điện thoại và email nhân viên được mã hóa AES trước khi lưu.",
            "Tài khoản LOCKED hoặc INACTIVE không đăng nhập được. Server cũng chặn Admin tự khóa, tự vô hiệu hóa hoặc tự hạ quyền chính mình.",
            "Audit log ghi lại các thao tác quan trọng như login, logout, tạo đơn, thanh toán và cập nhật kho.",
        ],
    ),
    (
        "6. Triển khai chức năng",
        [
            "Các module đã triển khai gồm socket foundation, authentication, role check, dashboard, POS, payment, menu, inventory, employee, CSV import/export, logging và audit.",
            "Màn hình POS là flow demo chính: tìm món, thêm món vào giỏ, tăng/giảm số lượng, xác nhận đơn, nhập tiền khách đưa, tính tiền thối và thanh toán.",
            "Sau thanh toán, đơn được đưa vào bảng đơn chờ món với mã đơn, danh sách món gộp, số lượng, tổng tiền và nút hoàn thành.",
            "Order/payment sử dụng transaction để đảm bảo dữ liệu đơn, thanh toán, doanh thu, kho và audit đồng bộ.",
            "Giao diện JavaFX có sidebar, trạng thái nút đang chọn, padding đồng nhất, bảng căn cột và hỗ trợ layout phù hợp cho màn hình nhỏ.",
        ],
    ),
    (
        "7. Kiểm thử và đóng gói",
        [
            "Maven build chạy thành công cho project multi-module.",
            "Socket test kiểm tra nhiều client có thể kết nối và nhận PING response đồng thời.",
            "Docker Compose chạy PostgreSQL và backend server, TCP server lắng nghe tại localhost:9000.",
            "Dữ liệu seed có tài khoản admin/staff, thực đơn tiếng Việt, kho, đơn hàng và dữ liệu dashboard để demo.",
            "Đã chuẩn bị batch scripts cho Windows: start backend, build client, run client, reset database và stop backend.",
        ],
    ),
    (
        "8. Kết luận",
        [
            "BrewMaster chứng minh được mô hình Java Desktop Client/Server với JavaFX, TCP Socket, JDBC DAO, PostgreSQL Docker, BCrypt, AES, CSV và Logback.",
            "Project tách rõ UI, network contract, business logic, security và persistence.",
            "Điểm mạnh nhất của demo là flow POS: đăng nhập, tìm món, tạo giỏ, xác nhận thanh toán, sinh mã đơn, hoàn thành đơn chờ món và cập nhật dashboard/kho.",
            "Hướng phát triển tiếp theo gồm in hóa đơn, khuyến mãi/discount, báo cáo nâng cao, quản lý nhà cung cấp và UI test tự động.",
        ],
    ),
    (
        "9. Nội dung slide và hình minh họa",
        [
            "Bộ slide được thiết kế theo phong cách Warm Terracotta phù hợp với sản phẩm POS quán cà phê, dùng nền kem, nâu đậm và điểm nhấn cam cà phê.",
            "Mỗi slide có một hình minh họa raster riêng: mockup POS, so sánh thủ công/POS, mục tiêu đồ án, tech stack, kiến trúc client-server, database, phân quyền, demo flow, bảo mật và roadmap.",
            "Slide kiến trúc thể hiện rõ JavaFX Client giao tiếp TCP Socket đến Server, sau đó đi qua Handler, Service, JDBC DAO và PostgreSQL Docker.",
            "Slide demo flow dùng timeline để trình bày luồng staff: đăng nhập, tìm món, thêm giỏ, xác nhận, thanh toán, tạo mã đơn và hoàn thành đơn chờ món.",
            "Slide bảo mật nhấn mạnh BCrypt, AES, session token, role permission và cơ chế chặn Admin tự khóa hoặc tự hạ quyền chính mình.",
        ],
    ),
]


def w_p(text: str, style: str | None = None) -> str:
    pstyle = f'<w:pPr><w:pStyle w:val="{style}"/></w:pPr>' if style else ""
    return f"<w:p>{pstyle}<w:r><w:t>{esc(text)}</w:t></w:r></w:p>"


def w_bullet(text: str) -> str:
    return (
        '<w:p><w:pPr><w:numPr><w:ilvl w:val="0"/><w:numId w:val="1"/></w:numPr></w:pPr>'
        f"<w:r><w:t>{esc(text)}</w:t></w:r></w:p>"
    )


def w_table(rows: list[list[str]]) -> str:
    table_rows = []
    for row in rows:
        cells = "".join(
            "<w:tc><w:tcPr><w:tcW w:w=\"3120\" w:type=\"dxa\"/></w:tcPr>"
            f"{w_p(cell)}</w:tc>"
            for cell in row
        )
        table_rows.append(f"<w:tr>{cells}</w:tr>")
    return (
        '<w:tbl><w:tblPr><w:tblW w:w="9360" w:type="dxa"/>'
        '<w:tblBorders><w:top w:val="single" w:sz="4" w:color="CCCCCC"/>'
        '<w:left w:val="single" w:sz="4" w:color="CCCCCC"/>'
        '<w:bottom w:val="single" w:sz="4" w:color="CCCCCC"/>'
        '<w:right w:val="single" w:sz="4" w:color="CCCCCC"/>'
        '<w:insideH w:val="single" w:sz="4" w:color="CCCCCC"/>'
        '<w:insideV w:val="single" w:sz="4" w:color="CCCCCC"/></w:tblBorders></w:tblPr>'
        + "".join(table_rows)
        + "</w:tbl>"
    )


def w_image(rid: str, caption: str, doc_pr_id: int) -> str:
    cx = 5486400
    cy = 3291840
    return f'''
<w:p><w:pPr><w:jc w:val="center"/></w:pPr><w:r><w:drawing>
  <wp:inline xmlns:wp="http://schemas.openxmlformats.org/drawingml/2006/wordprocessingDrawing" distT="0" distB="0" distL="0" distR="0">
    <wp:extent cx="{cx}" cy="{cy}"/>
    <wp:effectExtent l="0" t="0" r="0" b="0"/>
    <wp:docPr id="{doc_pr_id}" name="{esc(caption)}"/>
    <wp:cNvGraphicFramePr><a:graphicFrameLocks xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main" noChangeAspect="1"/></wp:cNvGraphicFramePr>
    <a:graphic xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main">
      <a:graphicData uri="http://schemas.openxmlformats.org/drawingml/2006/picture">
        <pic:pic xmlns:pic="http://schemas.openxmlformats.org/drawingml/2006/picture">
          <pic:nvPicPr><pic:cNvPr id="0" name="{esc(caption)}"/><pic:cNvPicPr/></pic:nvPicPr>
          <pic:blipFill><a:blip xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships" r:embed="{rid}"/><a:stretch><a:fillRect/></a:stretch></pic:blipFill>
          <pic:spPr><a:xfrm><a:off x="0" y="0"/><a:ext cx="{cx}" cy="{cy}"/></a:xfrm><a:prstGeom prst="rect"><a:avLst/></a:prstGeom></pic:spPr>
        </pic:pic>
      </a:graphicData>
    </a:graphic>
  </wp:inline>
</w:drawing></w:r></w:p>
<w:p><w:pPr><w:jc w:val="center"/><w:spacing w:after="180"/></w:pPr><w:r><w:rPr><w:i/><w:color w:val="67594D"/></w:rPr><w:t>{esc(caption)}</w:t></w:r></w:p>'''


def read_report_images() -> list[tuple[str, str, bytes]]:
    if not PPTX_IN.exists():
        return []

    images: list[tuple[str, str, bytes]] = []
    with zipfile.ZipFile(PPTX_IN) as z:
        for image_no, caption in REPORT_IMAGES:
            name = f"ppt/media/image-{image_no}-1.png"
            if name in z.namelist():
                rid = f"rIdImage{image_no}"
                images.append((rid, caption, z.read(name)))
    return images


def generate_docx() -> None:
    report_images = read_report_images()
    body = [
        w_p("BrewMaster Cafe Management System", "Title"),
        w_p("Báo cáo đồ án Java Desktop POS", "Subtitle"),
        w_p("Hệ thống quản lý quán cà phê theo hướng POS bán hàng tại quầy."),
        w_p("Tóm tắt", "Heading1"),
        w_p("BrewMaster là hệ thống POS desktop thương mại hóa ở mức MVP, sử dụng Java 21, JavaFX, TCP Socket, JDBC DAO, Service Layer, BCrypt, AES, CSV, Logback và PostgreSQL trong Docker."),
        w_table([
            ["Hạng mục", "Trạng thái", "Ghi chú"],
            ["Kiến trúc", "Hoàn thành", "Maven multi-module, JavaFX client, TCP server, shared DTOs"],
            ["Đăng nhập", "Hoàn thành", "BCrypt, session token, phân quyền theo role"],
            ["POS", "Hoàn thành", "Tìm món, giỏ hàng, thanh toán, đơn chờ món"],
            ["Quản lý", "Hoàn thành", "Thực đơn, kho, nhân viên, dashboard, CSV, audit"],
            ["Đóng gói", "Hoàn thành", "Windows scripts, README setup, CSV templates"],
        ]),
    ]
    for title, paragraphs in REPORT_SECTIONS:
        body.append(w_p(title, "Heading1"))
        for paragraph in paragraphs:
            body.append(w_bullet(paragraph))
        if title.startswith("9."):
            for idx, (rid, caption, _) in enumerate(report_images, start=1):
                body.append(w_image(rid, caption, idx))
    body.append(w_p("Appendix: Technology Stack", "Heading1"))
    for item in [
        "Java 21, Maven multi-module, JavaFX Client",
        "TCP Socket Client/Server with ExecutorService ThreadPool",
        "PostgreSQL in Docker, JDBC DAO Pattern, Service Layer",
        "BCrypt for passwords, AES for sensitive employee phone/email",
        "Logback, audit logs, CSV import/export, Docker backend deployment",
        "Windows setup scripts under packaging/windows and CSV templates under sample-data/csv",
    ]:
        body.append(w_bullet(item))

    document_xml = f'''<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">
  <w:body>
    {''.join(body)}
    <w:sectPr><w:pgSz w:w="12240" w:h="15840"/><w:pgMar w:top="1440" w:right="1440" w:bottom="1440" w:left="1440"/></w:sectPr>
  </w:body>
</w:document>'''

    styles_xml = '''<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:styles xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">
  <w:style w:type="paragraph" w:default="1" w:styleId="Normal"><w:name w:val="Normal"/><w:rPr><w:rFonts w:ascii="Arial"/><w:sz w:val="22"/></w:rPr></w:style>
  <w:style w:type="paragraph" w:styleId="Title"><w:name w:val="Title"/><w:pPr><w:spacing w:after="240"/></w:pPr><w:rPr><w:rFonts w:ascii="Arial"/><w:b/><w:sz w:val="40"/></w:rPr></w:style>
  <w:style w:type="paragraph" w:styleId="Subtitle"><w:name w:val="Subtitle"/><w:rPr><w:rFonts w:ascii="Arial"/><w:color w:val="8F4D2E"/><w:sz w:val="26"/></w:rPr></w:style>
  <w:style w:type="paragraph" w:styleId="Heading1"><w:name w:val="heading 1"/><w:basedOn w:val="Normal"/><w:pPr><w:spacing w:before="360" w:after="180"/></w:pPr><w:rPr><w:rFonts w:ascii="Arial"/><w:b/><w:sz w:val="30"/></w:rPr></w:style>
</w:styles>'''

    numbering_xml = '''<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:numbering xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">
  <w:abstractNum w:abstractNumId="1"><w:lvl w:ilvl="0"><w:start w:val="1"/><w:numFmt w:val="bullet"/><w:lvlText w:val="•"/><w:pPr><w:ind w:left="720" w:hanging="360"/></w:pPr></w:lvl></w:abstractNum>
  <w:num w:numId="1"><w:abstractNumId w:val="1"/></w:num>
</w:numbering>'''

    with zipfile.ZipFile(DOCX_OUT, "w", compression=zipfile.ZIP_DEFLATED) as z:
        z.writestr("[Content_Types].xml", '''<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Default Extension="png" ContentType="image/png"/>
  <Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/>
  <Override PartName="/word/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.styles+xml"/>
  <Override PartName="/word/numbering.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.numbering+xml"/>
</Types>''')
        z.writestr("_rels/.rels", '''<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/>
</Relationships>''')
        z.writestr("word/document.xml", document_xml)
        z.writestr("word/styles.xml", styles_xml)
        z.writestr("word/numbering.xml", numbering_xml)
        image_rels = "".join(
            f'<Relationship Id="{rid}" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/image" Target="media/report-image-{idx}.png"/>'
            for idx, (rid, _, _) in enumerate(report_images, start=1)
        )
        z.writestr("word/_rels/document.xml.rels", f'''<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>
  <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/numbering" Target="numbering.xml"/>
  {image_rels}
</Relationships>''')
        for idx, (_, _, data) in enumerate(report_images, start=1):
            z.writestr(f"word/media/report-image-{idx}.png", data)


def main() -> None:
    REPORTS.mkdir(exist_ok=True)
    generate_docx()
    print(DOCX_OUT)


if __name__ == "__main__":
    main()
