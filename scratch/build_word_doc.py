import docx
from docx import Document
from docx.shared import Inches, Pt, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT, WD_ALIGN_VERTICAL
from docx.oxml import parse_xml
from docx.oxml.ns import nsdecls
import os

def create_document(output_filename):
    doc = Document()

    # 0.75-inch margins all around
    sections = doc.sections
    for section in sections:
        section.top_margin = Inches(0.75)
        section.bottom_margin = Inches(0.75)
        section.left_margin = Inches(0.75)
        section.right_margin = Inches(0.75)

    # Base style
    style = doc.styles['Normal']
    font = style.font
    font.name = 'Arial'
    font.size = Pt(10)
    font.color.rgb = RGBColor(0x00, 0x00, 0x00)

    def add_title(text):
        p = doc.add_paragraph()
        p.paragraph_format.space_before = Pt(0)
        p.paragraph_format.space_after = Pt(12)
        run = p.add_run(text)
        run.font.name = 'Arial'
        run.font.size = Pt(22)
        run.bold = True
        return p

    def add_section_heading(text, space_before=10, space_after=3):
        p = doc.add_paragraph()
        p.paragraph_format.space_before = Pt(space_before)
        p.paragraph_format.space_after = Pt(space_after)
        p.paragraph_format.keep_with_next = True
        run = p.add_run(text)
        run.font.name = 'Arial'
        run.font.size = Pt(14)
        run.bold = True
        return p

    def add_body_p(text, space_after=3):
        p = doc.add_paragraph()
        p.paragraph_format.space_before = Pt(0)
        p.paragraph_format.space_after = Pt(space_after)
        p.paragraph_format.line_spacing = 1.12
        run = p.add_run(text)
        run.font.name = 'Arial'
        run.font.size = Pt(10)
        return p

    def add_bullet(bold_prefix, text):
        p = doc.add_paragraph(style='List Bullet')
        p.paragraph_format.space_before = Pt(0)
        p.paragraph_format.space_after = Pt(2)
        p.paragraph_format.line_spacing = 1.12
        r1 = p.add_run(bold_prefix + " ")
        r1.bold = True
        r1.font.name = 'Arial'
        r1.font.size = Pt(10)
        r2 = p.add_run(text)
        r2.font.name = 'Arial'
        r2.font.size = Pt(10)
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
                            <w:top w:w="60" w:type="dxa"/>
                            <w:bottom w:w="60" w:type="dxa"/>
                            <w:left w:w="100" w:type="dxa"/>
                            <w:right w:w="100" w:type="dxa"/>
                        </w:tcMar>
                    ''' % nsdecls('w'))
                    tcPr[0].append(mar)

                for p in cell.paragraphs:
                    p.paragraph_format.space_before = Pt(1)
                    p.paragraph_format.space_after = Pt(1)
                    p.paragraph_format.line_spacing = 1.05
                    for r in p.runs:
                        r.font.name = 'Arial'
                        r.font.size = Pt(9)
                        if row_idx == 0:
                            r.bold = True

    # ==========================================
    # PAGE 1: Overview, Architecture, Key Features, Core Entities
    # ==========================================
    add_title("Application design: Virtual Wardrobe System")

    add_section_heading("1. Overview", space_before=0)
    add_body_p(
        "A desktop-based Virtual Wardrobe System that allows users to catalogue clothing items with personal "
        "photos, swipe through garment combinations on a customized avatar, and evaluate style harmony. "
        "The system uses an interactive category-based fitting interface with persistent local file storage."
    )
    add_body_p("Main user roles: Customer, Stylist, Administrator.")

    add_section_heading("2. Architecture")
    add_body_p("Components:")
    add_bullet("● Frontend:", "Interactive CLI with real-time ASCII/Unicode avatar visualization, horizontal swipe controls per category, and structured menus.")
    add_bullet("● Backend API / Engine:", "Core object-oriented logic (DressingRoom swipe engine, StyleCoordinator compatibility evaluation, Outfit builder, and InputValidator).")
    add_bullet("● Database / Storage:", "Local file storage for serializing users, wardrobe inventory, saved outfits, and avatar settings, with configuration property support.")

    add_section_heading("3. Key Features")
    add_bullet("● CRUD:", "Manage Clothing Items, User Profiles, and Saved Outfits.")
    add_bullet("● Virtual Dressing Room:", "Category-based swiping across body slots (Top, Bottom, Shoes, etc.) with instant avatar preview.")
    add_bullet("● Style Harmony:", "Evaluate outfit style and seasonal compatibility; calculate harmony score (0–100).")
    add_bullet("● Outfits:", "Create, coordinate, and persist favorite outfit combinations.")
    add_bullet("● Reports:", "Generate wardrobe summaries, categorized inventories, and saved lookbooks.")

    add_section_heading("4. Core Entities")
    
    table1 = doc.add_table(rows=6, cols=3)
    t1_data = [
        ["Entity", "Attributes", "Relationships"],
        ["ClothingItem", "id, name, category, color, style, season, imagePath", "1..* Outfit"],
        ["Customer", "id, name, email, preferredStyle", "1..* Outfit"],
        ["UserAvatar", "id, name, skinTone, bodyType, heightCm", "1–1 Customer"],
        ["Outfit", "id, customerId, name, occasion, status", "belongs to Customer & ClothingItem"],
        ["Wardrobe", "id, customerId, totalItems, lastUpdated", "1–1 Customer"]
    ]

    for r_idx, row_values in enumerate(t1_data):
        for c_idx, val in enumerate(row_values):
            table1.rows[r_idx].cells[c_idx].paragraphs[0].text = val

    format_table(table1, [Inches(1.5), Inches(3.4), Inches(2.1)])

    # ==========================================
    # PAGE 2: Operations Description & UML Class Diagram
    # ==========================================
    doc.add_page_break()

    add_section_heading("5. Application Operations Description", space_before=0)
    
    table2 = doc.add_table(rows=7, cols=3)
    t2_data = [
        ["Operation / Endpoint", "Trigger / Method", "Description"],
        ["/dressing-room", "CLI / Action", "Launch Virtual Dressing Room swipe mode"],
        ["/inventory", "CLI / Action", "Display categorized wardrobe inventory"],
        ["/avatar", "CLI / Action", "Open avatar personalization view"],
        ["/swipe/{category}", "Swipe Keys", "Swipe forward/backward within category and equip on avatar"],
        ["/style/harmony", "Evaluation", "Calculate outfit harmony score (0–100) and identify clashes"],
        ["/outfits/save", "Action", "Validate essential pieces and save outfit to favorites"]
    ]

    for r_idx, row_values in enumerate(t2_data):
        for c_idx, val in enumerate(row_values):
            table2.rows[r_idx].cells[c_idx].paragraphs[0].text = val

    format_table(table2, [Inches(1.8), Inches(2.0), Inches(3.2)])

    add_section_heading("6. UML Class Diagram", space_before=14, space_after=6)
    
    if os.path.exists("scratch/class_diagram.png"):
        p_img1 = doc.add_paragraph()
        p_img1.alignment = WD_ALIGN_PARAGRAPH.CENTER
        p_img1.paragraph_format.space_before = Pt(4)
        p_img1.paragraph_format.space_after = Pt(4)
        p_img1.paragraph_format.line_spacing = 1.0
        run_img1 = p_img1.add_run()
        run_img1.add_picture("scratch/class_diagram.png", width=Inches(4.4))

    p_cap1 = doc.add_paragraph()
    p_cap1.paragraph_format.space_before = Pt(2)
    p_cap1.paragraph_format.space_after = Pt(0)
    p_cap1.paragraph_format.line_spacing = 1.0
    r_cap1 = p_cap1.add_run("* Class diagram created using Mermaid.js")
    r_cap1.font.name = 'Arial'
    r_cap1.font.size = Pt(9.5)

    # ==========================================
    # PAGE 3: Example Flow Diagram
    # ==========================================
    doc.add_page_break()

    add_section_heading("7. Example Flow Diagram (Dressing Room & Outfit Coordination)", space_before=0, space_after=8)

    if os.path.exists("scratch/flow_diagram.png"):
        p_img2 = doc.add_paragraph()
        p_img2.alignment = WD_ALIGN_PARAGRAPH.CENTER
        p_img2.paragraph_format.space_before = Pt(6)
        p_img2.paragraph_format.space_after = Pt(6)
        p_img2.paragraph_format.line_spacing = 1.0
        run_img2 = p_img2.add_run()
        run_img2.add_picture("scratch/flow_diagram.png", width=Inches(4.6))

    p_cap2 = doc.add_paragraph()
    p_cap2.paragraph_format.space_before = Pt(4)
    p_cap2.paragraph_format.space_after = Pt(0)
    p_cap2.paragraph_format.line_spacing = 1.0
    r_cap2 = p_cap2.add_run("* Flow diagram created using Mermaid.js")
    r_cap2.font.name = 'Arial'
    r_cap2.font.size = Pt(9.5)

    doc.save(output_filename)
    print(f"Document successfully created: {output_filename}")

if __name__ == '__main__':
    create_document("Application_Design_Virtual_Wardrobe.docx")
