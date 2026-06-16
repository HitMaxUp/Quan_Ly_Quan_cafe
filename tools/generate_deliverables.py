from __future__ import annotations

import html
import zipfile
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
REPORTS = ROOT / "reports"
DOCX_OUT = REPORTS / "BrewMaster_Report.docx"
PPTX_IN = REPORTS / "BrewMaster_Presentation.pptx"

REPORT_IMAGES = [
    (1, "Figure 1. POS sales screen mockup"),
    (5, "Figure 2. JavaFX Client - TCP Socket - Server - PostgreSQL architecture"),
    (6, "Figure 3. Main database table groups"),
    (8, "Figure 4. Counter sales demo flow"),
]


def esc(text: object) -> str:
    return html.escape(str(text), quote=True)


REPORT_SECTIONS = [
    (
        "1. Introduction",
        [
            "BrewMaster Cafe Management System is a desktop POS application for coffee shop operations, built with Java 21.",
            "The product focuses on counter sales: staff search menu items, add them to cart, confirm an order, receive cash, generate an order code, and complete pending orders.",
            "The project goal is to deliver a Java Desktop application that feels like a real POS product, not a basic CRUD student application.",
        ],
    ),
    (
        "2. Requirement Analysis",
        [
            "The system has two main user groups: Admin and Staff. Staff focus on POS sales, checkout, pending orders, and profile information. Admin users manage the dashboard, menu, inventory, employees, invoices, and CSV operations.",
            "Functional requirements include login, authorization, menu management, POS sales, cash checkout, pending orders, inventory management, employee management, dashboard, CSV import/export, logging, and audit history.",
            "Non-functional requirements include a clear desktop UI, server-side business logic, safe transactions, maintainable DAO/Service layering, encryption for sensitive data, and a Dockerized backend.",
        ],
    ),
    (
        "3. System Architecture",
        [
            "The project uses a Maven multi-module structure with shared, server-app, and client-app modules.",
            "The JavaFX client runs natively on the user's machine and communicates with the backend only through TCP Socket. The client never connects directly to PostgreSQL.",
            "The server handles authentication, authorization, business logic, transactions, logging, audit records, and database access through JDBC DAO classes.",
            "The TCP server uses an ExecutorService thread pool to support multiple simultaneous client connections.",
        ],
    ),
    (
        "4. Database Design",
        [
            "The main schema includes users, employees, menu_items, cafe_tables, orders, order_items, payments, ingredients, menu_item_ingredients, inventory_logs, and audit_logs.",
            "Orders and order_items store sales snapshots such as item name, unit price, quantity, and line total to preserve transaction history.",
            "Menu items use readable codes such as CF, TEA, and MT; tables use codes such as TB001 to make demo data and management screens clearer.",
            "Inventory is modeled through ingredients and inventory_logs, supporting low-stock alerts and stock movement history.",
            "The database uses foreign keys and check constraints to control roles, statuses, prices, quantities, payments, and inventory movements.",
        ],
    ),
    (
        "5. Security",
        [
            "Passwords are hashed with BCrypt before they are stored in the database.",
            "After successful login, the server returns a session token to the JavaFX client. Later requests must include this token for session validation.",
            "Permissions are enforced on the server by role. Staff cannot access administrative features such as employee management or sensitive configuration.",
            "Employee phone numbers and email addresses are encrypted with AES before storage.",
            "LOCKED or INACTIVE accounts cannot log in. The server also prevents an Admin from locking, disabling, or demoting their own account.",
            "Audit logs record important operations such as login, logout, order creation, payment, and inventory updates.",
        ],
    ),
    (
        "6. Implementation",
        [
            "Implemented modules include socket foundation, authentication, role checks, dashboard, POS, payment, menu, inventory, employee, CSV import/export, logging, and audit.",
            "The POS screen is the main demo flow: search items, add them to cart, increase/decrease quantities, confirm order, enter received cash, calculate change, and checkout.",
            "After checkout, the order appears in the pending orders table with an order code, grouped item summary, quantity, total amount, and completion action.",
            "Order/payment operations use transactions to keep order data, payment data, revenue, inventory, and audit records consistent.",
            "The JavaFX UI includes a sidebar, selected navigation state, consistent padding, aligned table columns, and layouts that work on smaller screens.",
        ],
    ),
    (
        "7. Testing and Packaging",
        [
            "The Maven build passes for the multi-module project.",
            "Socket tests verify that multiple clients can connect and receive PING responses at the same time.",
            "Docker Compose runs PostgreSQL and the backend server, with the TCP server listening on localhost:9000.",
            "Seed data includes admin/staff accounts, coffee shop menu items, inventory, orders, and dashboard data for demo purposes.",
            "Windows batch scripts are prepared for starting the backend, building the client, running the client, resetting the database, and stopping the backend.",
        ],
    ),
    (
        "8. Conclusion",
        [
            "BrewMaster demonstrates a Java Desktop Client/Server model using JavaFX, TCP Socket, JDBC DAO, PostgreSQL Docker, BCrypt, AES, CSV, and Logback.",
            "The project separates UI, network contracts, business logic, security, and persistence responsibilities.",
            "The strongest demo point is the POS flow: login, search items, build cart, confirm checkout, generate order code, complete pending order, and update dashboard/inventory.",
            "Future improvements include receipt printing, discounts/promotions, advanced reports, supplier management, and automated UI tests.",
        ],
    ),
    (
        "9. Slide Content and Visuals",
        [
            "The slide deck uses a Warm Terracotta style that matches a coffee shop POS product, with cream backgrounds, dark brown surfaces, and coffee-orange accents.",
            "Every slide includes a dedicated raster visual: POS mockup, manual-versus-POS comparison, project goals, tech stack, client-server architecture, database, role permissions, demo flow, security, and roadmap.",
            "The architecture slide clearly shows JavaFX Client communication through TCP Socket to the Server, then Handler, Service, JDBC DAO, and PostgreSQL Docker.",
            "The demo flow slide uses a timeline to explain the staff workflow: login, search items, cart, checkout, order code, and completion.",
            "The security slide highlights BCrypt, AES, session token, role permission, and prevention of Admin self-lock or self-demotion.",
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
        w_p("Java Desktop POS Project Report", "Subtitle"),
        w_p("A counter-sales POS management system for coffee shop operations."),
        w_p("Executive Summary", "Heading1"),
        w_p("BrewMaster is a commercial-style desktop POS MVP using Java 21, JavaFX, TCP Socket, JDBC DAO, Service Layer, BCrypt, AES, CSV, Logback, and PostgreSQL in Docker."),
        w_table([
            ["Area", "Status", "Notes"],
            ["Architecture", "Completed", "Maven multi-module, JavaFX client, TCP server, shared DTOs"],
            ["Authentication", "Completed", "BCrypt, session token, role-based permissions"],
            ["POS", "Completed", "Item search, cart, checkout, pending orders"],
            ["Management", "Completed", "Menu, inventory, employees, dashboard, CSV, audit"],
            ["Packaging", "Completed", "Windows scripts, README setup, CSV templates"],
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
