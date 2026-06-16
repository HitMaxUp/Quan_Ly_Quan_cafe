from __future__ import annotations

import html
import zipfile
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
REPORTS = ROOT / "reports"
DOCX_OUT = REPORTS / "BrewMaster_Report.docx"
PPTX_OUT = REPORTS / "BrewMaster_Presentation.pptx"


def esc(text: object) -> str:
    return html.escape(str(text), quote=True)


REPORT_SECTIONS = [
    (
        "Introduction",
        [
            "BrewMaster Cafe Management System is a Java 21 desktop application designed as a POS-centered coffee shop management system.",
            "The current product direction follows a simplified Highlands Coffee-style counter workflow: cashier selects menu items, confirms the order, receives payment, gives the customer an order code, and the pending order is completed when drinks are prepared.",
            "The project is scoped for a university final project but is intentionally shaped like a real cafe POS product rather than a generic CRUD application.",
        ],
    ),
    (
        "Requirement Analysis",
        [
            "Core users are administrators and staff. Staff focus on fast selling, payment, pending orders, and personal account actions. Administrators manage dashboard, menu, inventory, employees, CSV, and operational records.",
            "Functional requirements include authentication, role-based permissions, menu management, POS order creation, cash payment, pending order completion, inventory management, employee management, dashboard statistics, CSV import/export, logging, and audit history.",
            "Non-functional requirements include clear desktop workflows, server-side business logic, transaction safety, maintainable DAO/service layers, encrypted sensitive data, Dockerized backend infrastructure, and UI layouts suitable for repeated cafe operations.",
        ],
    ),
    (
        "Architecture",
        [
            "The system uses a Maven multi-module structure: shared, server-app, and client-app.",
            "The JavaFX client runs natively on the host machine and communicates only through TCP sockets. It never connects directly to PostgreSQL.",
            "The server owns all business logic, request dispatching, service orchestration, JDBC DAO access, transaction management, session management, audit logging, and response construction.",
            "The server socket uses an ExecutorService thread pool, allowing multiple clients to connect concurrently.",
        ],
    ),
    (
        "Database Design",
        [
            "The implemented schema includes users, employees, menu_items, cafe_tables, orders, order_items, payments, ingredients, menu_item_ingredients, inventory_logs, and audit_logs.",
            "Orders and order_items preserve sales snapshots for item name, unit price, quantity, and line total. Payments record method, status, amount, change amount, card simulation reference, and payment time.",
            "The menu uses clear business codes such as CF, TEA, and MT prefixes. Cafe table identifiers use readable codes such as TB001 for management clarity.",
            "Inventory is modeled through ingredients and inventory_logs, with optional menu-to-ingredient recipe mapping for deduction after paid orders.",
            "Foreign keys and check constraints protect account status, roles, table states, payment methods, non-negative prices, positive quantities, and valid inventory movements.",
        ],
    ),
    (
        "Security",
        [
            "Passwords are stored using BCrypt hashes. Authentication is handled on the server and returns a session token to the JavaFX client.",
            "Role permissions are resolved server-side. Handlers validate session tokens and permissions before executing protected operations.",
            "Sensitive employee phone and email fields are encrypted using AES before storage and decrypted only when preparing authorized responses.",
            "Temporary login lock is applied after repeated failed login attempts. The lock window is short for demo usability, and locked or inactive accounts cannot log in.",
            "The server prevents administrators from locking, deactivating, or demoting their own account in a way that would remove access to the system.",
            "Audit logging records important actions such as login, logout, order creation, payment, and inventory updates.",
        ],
    ),
    (
        "Implementation",
        [
            "Implemented modules include project skeleton, shared DTO contracts, TCP socket foundation, authentication, menu management, table management, POS order creation, payment, inventory, employee management, dashboard, CSV import/export, logging, and audit support.",
            "The POS module implements the main demo flow: search active menu items, add them to the cart, adjust quantity, confirm the payment view, calculate change, create a paid order, and push it into the pending order list.",
            "Pending orders show order code, combined item summary, quantity, total, and a completion action. Double-clicking an order displays its item detail and price information.",
            "Order creation and checkout/payment use JDBC transaction management with commit and rollback boundaries to keep order, payment, revenue, inventory, and audit data consistent.",
            "The JavaFX client provides the application shell, login screen, dashboard, POS screen, payment history, profile screen, and management screens for menu, table, inventory, employee, and CSV workflows.",
        ],
    ),
    (
        "Testing",
        [
            "Maven test execution passes for the multi-module project.",
            "A socket concurrency test verifies that multiple clients can connect and receive PING responses simultaneously.",
            "Docker verification confirms that PostgreSQL is healthy, the server container starts, and the TCP server listens on port 9000.",
            "A smoke test validates PING, LOGIN with the seeded admin account, and LOGOUT through the real socket path.",
            "Windows test packaging is prepared through batch scripts for starting Docker backend, building the JavaFX client, running the client, resetting database data, and stopping backend services.",
        ],
    ),
    (
        "Conclusion",
        [
            "BrewMaster demonstrates a realistic Java desktop POS architecture using JavaFX, TCP sockets, server-side services, JDBC DAOs, PostgreSQL, Docker, BCrypt, AES, CSV, and Logback.",
            "The project keeps a clear separation between UI, network contracts, business logic, security, and persistence.",
            "The strongest demo flow is the POS-centered path from login to item search, cart creation, payment confirmation, order code generation, pending order completion, dashboard update, and inventory visibility.",
        ],
    ),
]


SLIDES = [
    ("Problem", "Small cafes need fast order entry and reliable operational data.", ["Manual selling slows service", "Generic CRUD apps do not feel like POS", "Revenue and stock need immediate updates"]),
    ("Solution", "BrewMaster provides a desktop POS-centered cafe system.", ["JavaFX client for cashier workflows", "TCP socket server for business logic", "PostgreSQL backend in Docker"]),
    ("Product Overview", "The product is built around the cafe counter workflow.", ["Login by role", "Search menu items", "Build cart", "Confirm cash payment", "Track pending drinks"]),
    ("Architecture", "Client and database are separated by a socket server.", ["JavaFX native client", "Shared DTO contracts", "ExecutorService TCP server", "Service layer + JDBC DAO", "Dockerized PostgreSQL"]),
    ("Database", "Relational schema supports POS, management, and audit data.", ["users and encrypted employees", "coded menu_items and cafe_tables", "orders, order_items, payments", "ingredients and inventory_logs", "audit_logs"]),
    ("Security", "Server-side security protects every business operation.", ["BCrypt password verification", "Session token validation", "Role-based permission checks", "AES for employee phone/email", "Self-lock prevention"]),
    ("Demo Flow", "A staff member can complete the main cafe order cycle.", ["Login as staff", "Search and add drinks", "Confirm order summary", "Enter customer cash", "Complete pending order"]),
    ("Dashboard", "Dashboard turns POS actions into operational visibility.", ["Revenue today", "Orders today", "Active tables", "Low stock alerts", "Best-selling item list"]),
    ("Packaging", "The project is prepared for Windows testing.", ["Docker backend scripts", "JavaFX build/run batch files", "Database reset script", "CSV sample templates", "README setup checklist"]),
    ("Future Improvements", "Next iterations can strengthen reporting and operations.", ["Receipt printing", "Discounts and promotions", "Supplier purchase orders", "Advanced report filters", "Automated UI tests"]),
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


def generate_docx() -> None:
    body = [
        w_p("BrewMaster Cafe Management System", "Title"),
        w_p("Professional University Project Report", "Subtitle"),
        w_p("Prepared deliverable for the Java Desktop POS-centered cafe management system."),
        w_p("Executive Summary", "Heading1"),
        w_p("BrewMaster is designed as a commercial-style cafe POS product implemented with Java 21, JavaFX, TCP sockets, JDBC DAO, service layers, BCrypt, AES, CSV, Logback, and PostgreSQL in Docker."),
        w_table([
            ["Area", "Current Status", "Notes"],
            ["Architecture", "Implemented", "Maven multi-module, JavaFX client, TCP server, shared DTOs"],
            ["Authentication", "Implemented", "BCrypt verification, session token, role permissions"],
            ["POS Core", "Implemented", "Menu search, cart, payment confirmation, pending orders"],
            ["Management", "Implemented", "Menu, table, inventory, employee, dashboard, CSV, audit logging"],
            ["Packaging", "Implemented", "Windows batch scripts, setup guide, CSV templates"],
        ]),
    ]
    for title, paragraphs in REPORT_SECTIONS:
        body.append(w_p(title, "Heading1"))
        for paragraph in paragraphs:
            body.append(w_bullet(paragraph))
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
        z.writestr("word/_rels/document.xml.rels", '''<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>
  <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/numbering" Target="numbering.xml"/>
</Relationships>''')


def tx_body(text: str, size: int = 2400, bold: bool = False, color: str = "2D2018") -> str:
    bold_xml = ' b="1"' if bold else ""
    return (
        '<a:txBody><a:bodyPr wrap="square"/><a:lstStyle/><a:p>'
        f'<a:r><a:rPr lang="en-US" sz="{size}"{bold_xml}><a:solidFill><a:srgbClr val="{color}"/></a:solidFill></a:rPr><a:t>{esc(text)}</a:t></a:r>'
        '</a:p></a:txBody>'
    )


def shape(shape_id: int, x: int, y: int, cx: int, cy: int, text: str, fill: str, font: int = 2200, bold: bool = False, color: str = "2D2018") -> str:
    return f'''<p:sp>
<p:nvSpPr><p:cNvPr id="{shape_id}" name="Text {shape_id}"/><p:cNvSpPr txBox="1"/><p:nvPr/></p:nvSpPr>
<p:spPr><a:xfrm><a:off x="{x}" y="{y}"/><a:ext cx="{cx}" cy="{cy}"/></a:xfrm><a:prstGeom prst="roundRect"><a:avLst/></a:prstGeom><a:solidFill><a:srgbClr val="{fill}"/></a:solidFill><a:ln><a:solidFill><a:srgbClr val="{fill}"/></a:solidFill></a:ln></p:spPr>
{tx_body(text, font, bold, color)}
</p:sp>'''


def slide_xml(index: int, title: str, subtitle: str, bullets: list[str], dark: bool) -> str:
    bg = "2D2018" if dark else "F6F2EC"
    title_color = "F8EFE3" if dark else "2D2018"
    accent = "D99B5F"
    shapes = [
        shape(2, 500000, 380000, 6500000, 750000, title, bg, 3600, True, title_color),
        shape(3, 500000, 1150000, 6500000, 650000, subtitle, bg, 1900, False, title_color),
        shape(4, 8200000, 450000, 2600000, 2600000, f"{index:02d}", accent, 5400, True, "FFFFFF"),
    ]
    y = 2300000
    for i, bullet in enumerate(bullets, start=5):
        shapes.append(shape(i, 700000, y, 5600000, 540000, bullet, "FFFFFF" if not dark else "4A3528", 1700, False, "2D2018" if not dark else "F8EFE3"))
        y += 700000
    shapes.append(shape(20, 7600000, 3500000, 3200000, 1200000, "BrewMaster Cafe POS", "8F4D2E", 2100, True, "FFFFFF"))
    return f'''<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<p:sld xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships" xmlns:p="http://schemas.openxmlformats.org/presentationml/2006/main">
  <p:cSld><p:bg><p:bgPr><a:solidFill><a:srgbClr val="{bg}"/></a:solidFill></p:bgPr></p:bg><p:spTree>
    <p:nvGrpSpPr><p:cNvPr id="1" name=""/><p:cNvGrpSpPr/><p:nvPr/></p:nvGrpSpPr><p:grpSpPr><a:xfrm><a:off x="0" y="0"/><a:ext cx="0" cy="0"/><a:chOff x="0" y="0"/><a:chExt cx="0" cy="0"/></a:xfrm></p:grpSpPr>
    {''.join(shapes)}
  </p:spTree></p:cSld><p:clrMapOvr><a:masterClrMapping/></p:clrMapOvr>
</p:sld>'''


def generate_pptx() -> None:
    slide_overrides = "\n".join(
        f'<Override PartName="/ppt/slides/slide{i}.xml" ContentType="application/vnd.openxmlformats-officedocument.presentationml.slide+xml"/>'
        for i in range(1, len(SLIDES) + 1)
    )
    sld_ids = "\n".join(f'<p:sldId id="{255+i}" r:id="rId{i+1}"/>' for i in range(1, len(SLIDES) + 1))
    rels = ['<Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slideMaster" Target="slideMasters/slideMaster1.xml"/>']
    rels.extend(
        f'<Relationship Id="rId{i+1}" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slide" Target="slides/slide{i}.xml"/>'
        for i in range(1, len(SLIDES) + 1)
    )
    presentation = f'''<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<p:presentation xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships" xmlns:p="http://schemas.openxmlformats.org/presentationml/2006/main">
  <p:sldMasterIdLst><p:sldMasterId id="2147483648" r:id="rId1"/></p:sldMasterIdLst>
  <p:sldIdLst>{sld_ids}</p:sldIdLst>
  <p:sldSz cx="12192000" cy="6858000" type="wide"/><p:notesSz cx="6858000" cy="9144000"/>
</p:presentation>'''

    with zipfile.ZipFile(PPTX_OUT, "w", compression=zipfile.ZIP_DEFLATED) as z:
        z.writestr("[Content_Types].xml", f'''<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/ppt/presentation.xml" ContentType="application/vnd.openxmlformats-officedocument.presentationml.presentation.main+xml"/>
  <Override PartName="/ppt/slideMasters/slideMaster1.xml" ContentType="application/vnd.openxmlformats-officedocument.presentationml.slideMaster+xml"/>
  <Override PartName="/ppt/slideLayouts/slideLayout1.xml" ContentType="application/vnd.openxmlformats-officedocument.presentationml.slideLayout+xml"/>
  <Override PartName="/ppt/theme/theme1.xml" ContentType="application/vnd.openxmlformats-officedocument.theme+xml"/>
  {slide_overrides}
</Types>''')
        z.writestr("_rels/.rels", '''<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="ppt/presentation.xml"/>
</Relationships>''')
        z.writestr("ppt/presentation.xml", presentation)
        z.writestr("ppt/_rels/presentation.xml.rels", f'''<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">{''.join(rels)}</Relationships>''')
        z.writestr("ppt/slideMasters/slideMaster1.xml", '''<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<p:sldMaster xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships" xmlns:p="http://schemas.openxmlformats.org/presentationml/2006/main">
<p:cSld><p:spTree><p:nvGrpSpPr><p:cNvPr id="1" name=""/><p:cNvGrpSpPr/><p:nvPr/></p:nvGrpSpPr><p:grpSpPr><a:xfrm><a:off x="0" y="0"/><a:ext cx="0" cy="0"/><a:chOff x="0" y="0"/><a:chExt cx="0" cy="0"/></a:xfrm></p:grpSpPr></p:spTree></p:cSld><p:sldLayoutIdLst><p:sldLayoutId id="2147483649" r:id="rId1"/></p:sldLayoutIdLst><p:txStyles><p:titleStyle/><p:bodyStyle/><p:otherStyle/></p:txStyles></p:sldMaster>''')
        z.writestr("ppt/slideMasters/_rels/slideMaster1.xml.rels", '''<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
<Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slideLayout" Target="../slideLayouts/slideLayout1.xml"/>
<Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/theme" Target="../theme/theme1.xml"/>
</Relationships>''')
        z.writestr("ppt/slideLayouts/slideLayout1.xml", '''<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<p:sldLayout xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships" xmlns:p="http://schemas.openxmlformats.org/presentationml/2006/main" type="blank"><p:cSld name="Blank"><p:spTree><p:nvGrpSpPr><p:cNvPr id="1" name=""/><p:cNvGrpSpPr/><p:nvPr/></p:nvGrpSpPr><p:grpSpPr><a:xfrm><a:off x="0" y="0"/><a:ext cx="0" cy="0"/><a:chOff x="0" y="0"/><a:chExt cx="0" cy="0"/></a:xfrm></p:grpSpPr></p:spTree></p:cSld></p:sldLayout>''')
        z.writestr("ppt/slideLayouts/_rels/slideLayout1.xml.rels", '''<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slideMaster" Target="../slideMasters/slideMaster1.xml"/></Relationships>''')
        z.writestr("ppt/theme/theme1.xml", '''<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<a:theme xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main" name="BrewMaster"><a:themeElements><a:clrScheme name="BrewMaster"><a:dk1><a:srgbClr val="2D2018"/></a:dk1><a:lt1><a:srgbClr val="F6F2EC"/></a:lt1><a:dk2><a:srgbClr val="8F4D2E"/></a:dk2><a:lt2><a:srgbClr val="FFFFFF"/></a:lt2><a:accent1><a:srgbClr val="D99B5F"/></a:accent1><a:accent2><a:srgbClr val="8F4D2E"/></a:accent2><a:accent3><a:srgbClr val="137333"/></a:accent3><a:accent4><a:srgbClr val="B42318"/></a:accent4><a:accent5><a:srgbClr val="67594D"/></a:accent5><a:accent6><a:srgbClr val="EADFD3"/></a:accent6><a:hlink><a:srgbClr val="8F4D2E"/></a:hlink><a:folHlink><a:srgbClr val="67594D"/></a:folHlink></a:clrScheme><a:fontScheme name="Arial"><a:majorFont><a:latin typeface="Arial"/></a:majorFont><a:minorFont><a:latin typeface="Arial"/></a:minorFont></a:fontScheme><a:fmtScheme name="BrewMaster"><a:fillStyleLst/><a:lnStyleLst/><a:effectStyleLst/><a:bgFillStyleLst/></a:fmtScheme></a:themeElements></a:theme>''')
        for i, (title, subtitle, bullets) in enumerate(SLIDES, start=1):
            z.writestr(f"ppt/slides/slide{i}.xml", slide_xml(i, title, subtitle, bullets, dark=i in {1, 10}))
            z.writestr(f"ppt/slides/_rels/slide{i}.xml.rels", '''<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slideLayout" Target="../slideLayouts/slideLayout1.xml"/></Relationships>''')


def main() -> None:
    REPORTS.mkdir(exist_ok=True)
    generate_docx()
    generate_pptx()
    print(DOCX_OUT)
    print(PPTX_OUT)


if __name__ == "__main__":
    main()
