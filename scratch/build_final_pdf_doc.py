import docx
from docx import Document
from docx.shared import Inches, Pt, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT, WD_ALIGN_VERTICAL
from docx.oxml import parse_xml
from docx.oxml.ns import nsdecls
import os

def create_final_design_document(output_filename):
    doc = Document()

    # Exact clean margins matching the 3-page reference PDF
    for section in doc.sections:
        section.top_margin = Inches(0.70)
        section.bottom_margin = Inches(0.70)
        section.left_margin = Inches(0.75)
        section.right_margin = Inches(0.75)

    style = doc.styles['Normal']
    style.font.name = 'Arial'
    style.font.size = Pt(10)
    style.font.color.rgb = RGBColor(0x00, 0x00, 0x00)

    def add_title(text):
        p = doc.add_paragraph()
        p.paragraph_format.space_before = Pt(0)
        p.paragraph_format.space_after = Pt(10)
        run = p.add_run(text)
        run.font.name = 'Arial'
        run.font.size = Pt(21)
        run.bold = True
        return p

    def add_section_heading(text, space_before=9, space_after=3):
        p = doc.add_paragraph()
        p.paragraph_format.space_before = Pt(space_before)
        p.paragraph_format.space_after = Pt(space_after)
        p.paragraph_format.keep_with_next = True
        run = p.add_run(text)
        run.font.name = 'Arial'
        run.font.size = Pt(13.5)
        run.bold = True
        return p

    def add_body_p(text, space_after=3):
        p = doc.add_paragraph()
        p.paragraph_format.space_before = Pt(0)
        p.paragraph_format.space_after = Pt(space_after)
        p.paragraph_format.line_spacing = 1.12
        run = p.add_run(text)
        run.font.name = 'Arial'
        run.font.size = Pt(9.8)
        return p

    def add_bullet(bold_prefix, text):
        p = doc.add_paragraph()
        p.paragraph_format.left_indent = Inches(0.25)
        p.paragraph_format.first_line_indent = Inches(-0.15)
        p.paragraph_format.space_before = Pt(0)
        p.paragraph_format.space_after = Pt(2)
        p.paragraph_format.line_spacing = 1.10

        r_dot = p.add_run("●  ")
        r_dot.font.name = 'Arial'
        r_dot.font.size = Pt(8.5)

        r1 = p.add_run(bold_prefix + " ")
        r1.bold = True
        r1.font.name = 'Arial'
        r1.font.size = Pt(9.6)

        r2 = p.add_run(text)
        r2.font.name = 'Arial'
        r2.font.size = Pt(9.6)
        return p

    def format_table(table, col_widths):
        table.alignment = WD_TABLE_ALIGNMENT.CENTER
        tblPr = table._element.xpath('w:tblPr')
        if tblPr:
            borders = parse_xml(r'''
                <w:tblBorders %s>
                    <w:top w:val="single" w:sz="6" w:space="0" w:color="000000"/>
                    <w:left w:val="single" w:sz="6" w:space="0" w:color="000000"/>
                    <w:bottom w:val="single" w:sz="6" w:space="0" w:color="000000"/>
                    <w:right w:val="single" w:sz="6" w:space="0" w:color="000000"/>
                    <w:insideH w:val="single" w:sz="4" w:space="0" w:color="000000"/>
                    <w:insideV w:val="single" w:sz="4" w:space="0" w:color="000000"/>
                </w:tblBorders>
            ''' % nsdecls('w'))
            tblPr[0].append(borders)

        for row_idx, row in enumerate(table.rows):
            trPr = row._element.xpath('w:trPr')
            if not trPr:
                trPr = parse_xml(r'<w:trPr %s><w:cantSplit/></w:trPr>' % nsdecls('w'))
                row._element.insert(0, trPr)
            else:
                trPr[0].append(parse_xml(r'<w:cantSplit %s/>' % nsdecls('w')))

            for col_idx, cell in enumerate(row.cells):
                cell.width = col_widths[col_idx]
                cell.vertical_alignment = WD_ALIGN_VERTICAL.CENTER
                tcPr = cell._element.xpath('w:tcPr')
                if tcPr:
                    mar = parse_xml(r'''
                        <w:tcMar %s>
                            <w:top w:w="50" w:type="dxa"/>
                            <w:bottom w:w="50" w:type="dxa"/>
                            <w:left w:w="90" w:type="dxa"/>
                            <w:right w:w="90" w:type="dxa"/>
                        </w:tcMar>
                    ''' % nsdecls('w'))
                    tcPr[0].append(mar)

                for p in cell.paragraphs:
                    p.paragraph_format.space_before = Pt(1)
                    p.paragraph_format.space_after = Pt(1)
                    p.paragraph_format.line_spacing = 1.05
                    for r in p.runs:
                        r.font.name = 'Arial'
                        r.font.size = Pt(9.0)
                        if row_idx == 0:
                            r.bold = True

    # =========================================================================
    # PAGE 1: Overview, Architecture, Key Features, Core Entities
    # =========================================================================
    add_title("Application design: Virtual Wardrobe System")

    add_section_heading("1. Overview", space_before=0)
    add_body_p(
        "A Java 21 client-server Virtual Wardrobe & Avatar Outfit Matcher that allows customers to catalog "
        "garments with local photos, customize a personal avatar, swipe through clothing combinations in a "
        "graphical dressing room, and manage saved outfits. The system uses a multi-threaded TCP Socket server "
        "backed by JDBC persistence, role-based access control, and a three-scene JavaFX desktop interface."
    )
    add_body_p("Main user roles: Customer, Stylist, Administrator.")

    add_section_heading("2. Architecture")
    add_body_p("Components:")
    add_bullet("Frontend:", "JavaFX Desktop UI with 3 distinct scenes (Login & Avatar Studio, Virtual Dressing Room & Swipe Matcher, Wardrobe Catalog & Role Admin) plus interactive CLI modes.")
    add_bullet("Backend Server & Engine:", "Java 21 multi-threaded TCP Socket Server (WardrobeServer using ServerSocket & thread pool), parallel OutfitMatchAnalyzer threads, DressingRoom style engine, and InputValidator.")
    add_bullet("Database & Storage:", "JDBC relational database (H2 embedded in MySQL mode / MySQL Connector) storing users, roles, avatars, clothing items, and outfits, plus local file persistence.")

    add_section_heading("3. Key Features")
    add_bullet("Auth & Roles:", "Register and login with SHA-256 hashed credentials and distinct access levels (CUSTOMER, STYLIST, ADMIN).")
    add_bullet("CRUD:", "Manage Clothing Items (with local photo paths), User Avatars, and Saved Outfits over TCP Sockets and JDBC.")
    add_bullet("Virtual Dressing Room:", "Swipe across categories (TOP, BOTTOM, FOOTWEAR, OUTERWEAR, ACCESSORY) on a customized graphical avatar.")
    add_bullet("Style Harmony & Threads:", "Evaluate outfit harmony (0–100), detect seasonal/style clashes, and find top matches concurrently with worker threads.")
    add_bullet("Validation & Testing:", "Strict InputValidator checks before database queries and comprehensive JUnit 5 tests covering constructors and behavior.")

    add_section_heading("4. Core Entities")

    table1 = doc.add_table(rows=6, cols=3)
    t1_data = [
        ["Entity", "Attributes", "Relationships"],
        ["UserAccount", "id, username, passwordHash, role, email, createdAt", "1..* ClothingItem, 1–1 UserAvatar"],
        ["UserAvatar", "id, userId, avatarName, skinTone, bodyType, heightCm", "1–1 UserAccount, 1 Outfit"],
        ["ClothingItem", "id, userId, name, category, color, style, season, imagePath", "N..M Outfit (via OutfitItem)"],
        ["Outfit", "id, userId, name, occasion, isFavorite, harmonyScore", "belongs to UserAccount & ClothingItem"],
        ["Wardrobe", "ownerName, allClothes, savedOutfits, favoriteOutfits", "aggregates 0..* ClothingItem & Outfit"]
    ]
    for r_idx, row_values in enumerate(t1_data):
        for c_idx, val in enumerate(row_values):
            table1.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    format_table(table1, [Inches(1.4), Inches(3.4), Inches(2.2)])

    # =========================================================================
    # PAGE 2: Socket API Description & UML Class Diagram
    # =========================================================================
    doc.add_page_break()

    add_section_heading("5. Socket API & Operations Description", space_before=0)

    table2 = doc.add_table(rows=7, cols=3)
    t2_data = [
        ["Socket Command / Endpoint", "Transport / Role Access", "Description"],
        ["LOGIN / REGISTER", "TCP Socket (Public)", "Authenticate credentials or register a new Customer account"],
        ["GET_AVATAR / UPDATE_AVATAR", "TCP Socket (Owner, Admin)", "Query or upsert avatar traits (skin tone, build, height) in JDBC"],
        ["GET_ITEMS / ADD_ITEM / UPDATE_ITEM", "TCP Socket (Owner, Admin)", "Query, insert, or update clothing items and photo paths in DB"],
        ["GET_OUTFITS / SAVE_OUTFIT", "TCP Socket (Owner, Admin)", "Query or persist outfits & outfit_items via JDBC transaction"],
        ["FIND_BEST_OUTFITS", "TCP Socket (Worker Threads)", "Analyze harmonious outfit combinations concurrently across threads"],
        ["GET_USERS / UPDATE_USER_ROLE", "TCP Socket (Admin Only)", "Query user accounts or modify access roles in JDBC"]
    ]
    for r_idx, row_values in enumerate(t2_data):
        for c_idx, val in enumerate(row_values):
            table2.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    format_table(table2, [Inches(2.3), Inches(1.8), Inches(2.9)])

    add_section_heading("6. UML Class Diagram", space_before=12, space_after=4)

    if os.path.exists("scratch/final_class_diagram.png"):
        p_img1 = doc.add_paragraph()
        p_img1.alignment = WD_ALIGN_PARAGRAPH.CENTER
        p_img1.paragraph_format.space_before = Pt(2)
        p_img1.paragraph_format.space_after = Pt(2)
        p_img1.paragraph_format.line_spacing = 1.0
        run_img1 = p_img1.add_run()
        run_img1.add_picture("scratch/final_class_diagram.png", width=Inches(4.7))

    p_cap1 = doc.add_paragraph()
    p_cap1.paragraph_format.space_before = Pt(2)
    p_cap1.paragraph_format.space_after = Pt(0)
    p_cap1.paragraph_format.line_spacing = 1.0
    r_cap1 = p_cap1.add_run("* Class diagram created using ")
    r_cap1.font.name = 'Arial'
    r_cap1.font.size = Pt(9.5)
    r_cap1_link = p_cap1.add_run("Mermaid.js")
    r_cap1_link.font.name = 'Arial'
    r_cap1_link.font.size = Pt(9.5)
    r_cap1_link.underline = True
    r_cap1_link.font.color.rgb = RGBColor(0x1D, 0x4E, 0xD8)

    # =========================================================================
    # PAGE 3: Example Flow Diagram
    # =========================================================================
    doc.add_page_break()

    add_section_heading("7. Example Flow Diagram (Dressing Room & Save Outfit)", space_before=0, space_after=8)

    if os.path.exists("scratch/final_flow_diagram.png"):
        p_img2 = doc.add_paragraph()
        p_img2.alignment = WD_ALIGN_PARAGRAPH.CENTER
        p_img2.paragraph_format.space_before = Pt(4)
        p_img2.paragraph_format.space_after = Pt(6)
        p_img2.paragraph_format.line_spacing = 1.0
        run_img2 = p_img2.add_run()
        run_img2.add_picture("scratch/final_flow_diagram.png", width=Inches(4.9))

    p_cap2 = doc.add_paragraph()
    p_cap2.paragraph_format.space_before = Pt(4)
    p_cap2.paragraph_format.space_after = Pt(0)
    p_cap2.paragraph_format.line_spacing = 1.0
    r_cap2 = p_cap2.add_run("* Flow diagram created using ")
    r_cap2.font.name = 'Arial'
    r_cap2.font.size = Pt(9.5)
    r_cap2_link = p_cap2.add_run("Mermaid.js")
    r_cap2_link.font.name = 'Arial'
    r_cap2_link.font.size = Pt(9.5)
    r_cap2_link.underline = True
    r_cap2_link.font.color.rgb = RGBColor(0x1D, 0x4E, 0xD8)

    doc.save(output_filename)
    print(f"Successfully created: {output_filename}")

if __name__ == '__main__':
    create_final_design_document("Application_Design_Virtual_Wardrobe_Final.docx")
