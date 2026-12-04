import docx
from docx import Document
from docx.shared import Inches, Pt, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT, WD_ALIGN_VERTICAL
from docx.oxml import parse_xml, OxmlElement
from docx.oxml.ns import nsdecls, qn
import os

def create_combined_document(output_filename):
    doc = Document()

    # Section Margins: 0.65 in top/bottom, 0.70 in left/right
    for section in doc.sections:
        section.top_margin = Inches(0.65)
        section.bottom_margin = Inches(0.65)
        section.left_margin = Inches(0.70)
        section.right_margin = Inches(0.70)
        section.different_first_page_header_footer = False

        # Configure Header & Footer
        footer = section.footer
        f_p = footer.paragraphs[0]
        f_p.alignment = WD_ALIGN_PARAGRAPH.RIGHT
        f_p.paragraph_format.space_before = Pt(4)
        f_p.paragraph_format.space_after = Pt(0)
        
        # Add subtle top border to footer
        pPr = f_p._element.get_or_add_pPr()
        pBdr = parse_xml(r'<w:pBdr %s><w:top w:val="single" w:sz="4" w:space="4" w:color="CBD5E1"/></w:pBdr>' % nsdecls('w'))
        pPr.append(pBdr)

        f_run1 = f_p.add_run("Application Design Specification: Virtual Wardrobe System          ")
        f_run1.font.name = 'Arial'
        f_run1.font.size = Pt(8.5)
        f_run1.font.color.rgb = RGBColor(0x64, 0x74, 0x8B)

        f_run2 = f_p.add_run("Page ")
        f_run2.font.name = 'Arial'
        f_run2.font.size = Pt(8.5)
        f_run2.font.color.rgb = RGBColor(0x64, 0x74, 0x8B)
        
        fldSimple = parse_xml(r'<w:fldSimple %s w:instr="PAGE"/>' % nsdecls('w'))
        f_p._element.append(fldSimple)

        f_run3 = f_p.add_run(" of ")
        f_run3.font.name = 'Arial'
        f_run3.font.size = Pt(8.5)
        f_run3.font.color.rgb = RGBColor(0x64, 0x74, 0x8B)

        fldSimple2 = parse_xml(r'<w:fldSimple %s w:instr="NUMPAGES"/>' % nsdecls('w'))
        f_p._element.append(fldSimple2)

    # Base Normal Style
    normal = doc.styles['Normal']
    normal.font.name = 'Arial'
    normal.font.size = Pt(9.5)
    normal.font.color.rgb = RGBColor(0x1E, 0x29, 0x3B)

    def add_super_title(text):
        p = doc.add_paragraph()
        p.paragraph_format.space_before = Pt(0)
        p.paragraph_format.space_after = Pt(2)
        run = p.add_run(text.upper())
        run.font.name = 'Arial'
        run.font.size = Pt(8.5)
        run.bold = True
        run.font.color.rgb = RGBColor(0x25, 0x63, 0xEB) # Blue
        return p

    def add_main_title(text):
        p = doc.add_paragraph()
        p.paragraph_format.space_before = Pt(0)
        p.paragraph_format.space_after = Pt(2)
        run = p.add_run(text)
        run.font.name = 'Arial'
        run.font.size = Pt(18)
        run.bold = True
        run.font.color.rgb = RGBColor(0x0F, 0x17, 0x2A) # Slate 900
        return p

    def add_subtitle(text):
        p = doc.add_paragraph()
        p.paragraph_format.space_before = Pt(0)
        p.paragraph_format.space_after = Pt(5)
        run = p.add_run(text)
        run.font.name = 'Arial'
        run.font.size = Pt(9.5)
        run.font.color.rgb = RGBColor(0x47, 0x55, 0x69) # Slate 600

        pPr = p._element.get_or_add_pPr()
        pBdr = parse_xml(r'<w:pBdr %s><w:bottom w:val="single" w:sz="12" w:space="5" w:color="2563EB"/></w:pBdr>' % nsdecls('w'))
        pPr.append(pBdr)
        return p

    def add_heading(text, space_before=7, space_after=2):
        p = doc.add_paragraph()
        p.paragraph_format.space_before = Pt(space_before)
        p.paragraph_format.space_after = Pt(space_after)
        p.paragraph_format.keep_with_next = True
        run = p.add_run(text)
        run.font.name = 'Arial'
        run.font.size = Pt(11.5)
        run.bold = True
        run.font.color.rgb = RGBColor(0x1E, 0x3A, 0x8A) # Deep Navy
        return p

    def add_body(text, space_after=3):
        p = doc.add_paragraph()
        p.paragraph_format.space_before = Pt(0)
        p.paragraph_format.space_after = Pt(space_after)
        p.paragraph_format.line_spacing = 1.10
        run = p.add_run(text)
        run.font.name = 'Arial'
        run.font.size = Pt(9.0)
        run.font.color.rgb = RGBColor(0x1E, 0x29, 0x3B)
        return p

    def add_feature_item(letter, bold_title, description):
        p = doc.add_paragraph()
        p.paragraph_format.left_indent = Inches(0.18)
        p.paragraph_format.space_before = Pt(0)
        p.paragraph_format.space_after = Pt(2.0)
        p.paragraph_format.line_spacing = 1.08

        r0 = p.add_run(f"{letter}. ")
        r0.bold = True
        r0.font.name = 'Arial'
        r0.font.size = Pt(8.8)
        r0.font.color.rgb = RGBColor(0x1E, 0x3A, 0x8A)

        r1 = p.add_run(bold_title + ": ")
        r1.bold = True
        r1.font.name = 'Arial'
        r1.font.size = Pt(8.8)
        r1.font.color.rgb = RGBColor(0x0F, 0x17, 0x2A)

        r2 = p.add_run(description)
        r2.font.name = 'Arial'
        r2.font.size = Pt(8.8)
        r2.font.color.rgb = RGBColor(0x33, 0x41, 0x55)
        return p

    def format_table(table, col_widths, header_bg="F1F5F9"):
        table.alignment = WD_TABLE_ALIGNMENT.CENTER
        tblPr = table._element.xpath('w:tblPr')
        if tblPr:
            borders = parse_xml(r'''
                <w:tblBorders %s>
                    <w:top w:val="single" w:sz="4" w:space="0" w:color="CBD5E1"/>
                    <w:left w:val="single" w:sz="4" w:space="0" w:color="CBD5E1"/>
                    <w:bottom w:val="single" w:sz="4" w:space="0" w:color="CBD5E1"/>
                    <w:right w:val="single" w:sz="4" w:space="0" w:color="CBD5E1"/>
                    <w:insideH w:val="single" w:sz="4" w:space="0" w:color="E2E8F0"/>
                    <w:insideV w:val="single" w:sz="4" w:space="0" w:color="E2E8F0"/>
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
                            <w:top w:w="45" w:type="dxa"/>
                            <w:bottom w:w="45" w:type="dxa"/>
                            <w:left w:w="75" w:type="dxa"/>
                            <w:right w:w="75" w:type="dxa"/>
                        </w:tcMar>
                    ''' % nsdecls('w'))
                    tcPr[0].append(mar)

                    if row_idx == 0:
                        shd = parse_xml(r'<w:shd %s w:fill="%s"/>' % (nsdecls('w'), header_bg))
                        tcPr[0].append(shd)

                for p in cell.paragraphs:
                    p.paragraph_format.space_before = Pt(1)
                    p.paragraph_format.space_after = Pt(1)
                    p.paragraph_format.line_spacing = 1.05
                    for r in p.runs:
                        r.font.name = 'Arial'
                        r.font.size = Pt(8.5)
                        if row_idx == 0:
                            r.bold = True
                            r.font.color.rgb = RGBColor(0x0F, 0x17, 0x2A)
                        else:
                            r.font.color.rgb = RGBColor(0x1E, 0x29, 0x3B)

    # =========================================================================
    # PAGE 1: Specification Header, Overview, Tech Stack, Key Features, Entities
    # =========================================================================
    add_super_title("SOFTWARE APPLICATION DESIGN & ARCHITECTURE SPECIFICATION")
    add_main_title("Application Design: Virtual Wardrobe & Outfit Matcher")
    add_subtitle("Desktop Application · Java 21 LTS · Local Storage with Planned MySQL Migration · Style Harmony Engine")

    add_heading("1. Description of the Application", space_before=4, space_after=2)
    add_body(
        "A desktop-based Virtual Wardrobe & Outfit Matching System that enables users to catalog personal clothing items "
        "with local photo attachments, customize a lifelike avatar to match their physical attributes, and swipe through "
        "garment combinations across discrete body slots in an interactive dressing room. The application evaluates style "
        "and seasonal harmony, detects fashion clashes, and persists curated lookbooks. While initial development utilizes "
        "structured local file storage, the persistence architecture is decoupled via repository abstractions to transition "
        "to a centralized MySQL relational database in subsequent production phases."
    )

    table_tech = doc.add_table(rows=6, cols=2)
    tech_data = [
        ["Component", "Technology / Specification"],
        ["Programming Language", "Java 21 (JDK 21 LTS: Records, Pattern Matching, Sequenced Collections)"],
        ["Application Architecture", "Modular Object-Oriented Architecture (Model, Service, Validation, Config)"],
        ["User Interface & Fitting", "Interactive CLI with ASCII/Unicode Avatar Visualization & Category Swiping"],
        ["Image & Asset Binding", "Local filesystem photo binding with relative path resolution (/images)"],
        ["Database & Persistence", "Local file storage (/data), architected for planned migration to MySQL (JDBC/JPA target)"]
    ]
    for r_idx, row in enumerate(tech_data):
        for c_idx, val in enumerate(row):
            table_tech.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    format_table(table_tech, [Inches(2.2), Inches(4.9)], header_bg="E2E8F0")

    add_heading("2. Key Functionalities of the Application", space_before=6, space_after=2)
    add_feature_item("a", "Wardrobe Cataloguing & Photo Attachment", 
                     "Register garments with descriptive labels, categories (Top, Bottom, Shoes, Jacket, Accessory), color palette, seasonal tag, and local image file paths.")
    add_feature_item("b", "Avatar Personalization & Silhouette", 
                     "Configure avatar skin tone, body build, and height (cm) to mirror the user's physique for realistic visual clothing proportioning.")
    add_feature_item("c", "Virtual Dressing Room & Swipe Engine", 
                     "Seamlessly cycle through wardrobe items across body categories using horizontal swipe controls (Next/Prev) with instant ASCII preview.")
    add_feature_item("d", "Style Harmony & Seasonal Scoring", 
                     "Evaluate equipped combinations using a rule-based harmony engine, computing a 0–100 coherence score and flagging color or seasonal clashes.")
    add_feature_item("e", "Outfit Lookbook & Persistence Lifecycle", 
                     "Assemble, validate essential layers (Top + Bottom + Shoes), tag occasions, and persist favorite looks to disk, structured for direct relational ingestion into MySQL.")

    add_heading("3. Core Entities & Class Attributes", space_before=5, space_after=2)
    add_feature_item("a", "Class UserAvatar", 
                     "avatarName (String), skinTone (String), bodyType (String), heightCm (int), equippedSlots (Map<ClothingCategory, ClothingItem>).")
    add_feature_item("b", "Class ClothingItem", 
                     "id (String), name (String), category (ClothingCategory), color (String), style (String), season (String), imagePath (String). Implements Wearable.")
    add_feature_item("c", "Class Outfit", 
                     "name (String), occasion (String), isFavorite (boolean), items (List<ClothingItem>). Implements StyleCoordinator.")
    add_feature_item("d", "Class Wardrobe", 
                     "ownerName (String), allClothes (List<ClothingItem>), savedOutfits (List<Outfit>), categoryIndex (Map<ClothingCategory, List<ClothingItem>>).")

    # =========================================================================
    # PAGE 2: Entity Relationships Table, Operations Table, UML Class Diagram
    # =========================================================================
    doc.add_page_break()

    add_heading("4. Entity Relationships & Operations Mapping", space_before=0, space_after=3)
    
    table_rel = doc.add_table(rows=5, cols=3)
    rel_data = [
        ["Relationship", "Cardinality", "Relational MySQL & Storage Mapping"],
        ["Wardrobe → ClothingItem", "1 : N", "Aggregates owned garments via List<ClothingItem>; maps to MySQL 'clothing_items' table."],
        ["Wardrobe → Outfit", "1 : N", "Maintains curated outfits via List<Outfit>; maps to MySQL 'outfits' relational table."],
        ["Outfit ↔ ClothingItem", "N : M", "Outfits reference shared garments; mapped via 'outfit_items' junction table in MySQL."],
        ["UserAvatar ↔ ClothingItem", "1 : 1..*", "Equipped avatar body slots reference garments; maps to 'avatar_equipped_slots' in MySQL."]
    ]
    for r_idx, row in enumerate(rel_data):
        for c_idx, val in enumerate(row):
            table_rel.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    format_table(table_rel, [Inches(2.1), Inches(1.1), Inches(3.9)], header_bg="E2E8F0")

    p_op = doc.add_paragraph()
    p_op.paragraph_format.space_before = Pt(5)
    p_op.paragraph_format.space_after = Pt(2)
    r_op = p_op.add_run("Application Action & Event Flow:")
    r_op.bold = True
    r_op.font.name = 'Arial'
    r_op.font.size = Pt(9.5)
    r_op.font.color.rgb = RGBColor(0x1E, 0x3A, 0x8A)

    table_ops = doc.add_table(rows=7, cols=3)
    ops_data = [
        ["Operation / Action", "Trigger / Event", "Description & State Transition"],
        ["/wardrobe/add", "Menu Action", "Validate and register a new clothing item with photo path and attributes."],
        ["/dressing-room/enter", "Menu Action", "Initialize Dressing Room engine and load active avatar fitting profile."],
        ["/dressing-room/swipe", "Swipe Keys (N/P)", "Cycle through garment category; updates avatar slot and ASCII visual render."],
        ["/avatar/customize", "Menu Action", "Update skin tone, physique silhouette, and height in persistent configuration."],
        ["/style/harmony", "Evaluation Action", "Compute harmony score (0–100), identify color clashes and seasonal mismatch."],
        ["/outfits/save", "Action", "Validate required layers (Top, Bottom, Shoes) and append outfit to lookbook."]
    ]
    for r_idx, row in enumerate(ops_data):
        for c_idx, val in enumerate(row):
            table_ops.rows[r_idx].cells[c_idx].paragraphs[0].text = val
    format_table(table_ops, [Inches(1.8), Inches(1.6), Inches(3.7)], header_bg="E2E8F0")

    add_heading("5. UML Class Diagram", space_before=7, space_after=3)

    if os.path.exists("scratch/combined_class_diagram.png"):
        p_img1 = doc.add_paragraph()
        p_img1.alignment = WD_ALIGN_PARAGRAPH.CENTER
        p_img1.paragraph_format.space_before = Pt(2)
        p_img1.paragraph_format.space_after = Pt(2)
        p_img1.paragraph_format.line_spacing = 1.0
        r_img1 = p_img1.add_run()
        r_img1.add_picture("scratch/combined_class_diagram.png", width=Inches(4.8))

    p_cap1 = doc.add_paragraph()
    p_cap1.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p_cap1.paragraph_format.space_before = Pt(1)
    p_cap1.paragraph_format.space_after = Pt(0)
    p_cap1.paragraph_format.line_spacing = 1.0
    r_cap1 = p_cap1.add_run("Figure 1: UML Class Diagram (Domain Model & Class Relationships)")
    r_cap1.font.name = 'Arial'
    r_cap1.font.size = Pt(8.5)
    r_cap1.bold = True
    r_cap1.font.color.rgb = RGBColor(0x47, 0x55, 0x69)

    # =========================================================================
    # PAGE 3: Sequence Flow Diagram & Operational Workflow Logic
    # =========================================================================
    doc.add_page_break()

    add_heading("6. Example Interaction Flow Diagram (Dressing Room & Outfit Coordination)", space_before=0, space_after=3)

    if os.path.exists("scratch/combined_sequence_diagram.png"):
        p_img2 = doc.add_paragraph()
        p_img2.alignment = WD_ALIGN_PARAGRAPH.CENTER
        p_img2.paragraph_format.space_before = Pt(3)
        p_img2.paragraph_format.space_after = Pt(2)
        p_img2.paragraph_format.line_spacing = 1.0
        r_img2 = p_img2.add_run()
        r_img2.add_picture("scratch/combined_sequence_diagram.png", width=Inches(5.7))

    p_cap2 = doc.add_paragraph()
    p_cap2.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p_cap2.paragraph_format.space_before = Pt(1)
    p_cap2.paragraph_format.space_after = Pt(5)
    p_cap2.paragraph_format.line_spacing = 1.0
    r_cap2 = p_cap2.add_run("Figure 2: UML Sequence Flow Diagram (Dressing Room Swiping, Style Harmony & Storage Persistence)")
    r_cap2.font.name = 'Arial'
    r_cap2.font.size = Pt(8.5)
    r_cap2.bold = True
    r_cap2.font.color.rgb = RGBColor(0x47, 0x55, 0x69)

    add_heading("7. Operational Workflow & Interaction Logic", space_before=4, space_after=2)
    add_body(
        "• State Initialization: On launch, the system loads the user's customized avatar physique and indexed wardrobe "
        "from the configured data source. If no existing file is found, clean defaults are initialized, and the user enters the main control dashboard."
    )
    add_body(
        "• Interactive Category Swiping: Within the Virtual Dressing Room, the user navigates across body categories (Top, Bottom, "
        "Shoes, Jacket, Accessory). Pressing Next or Previous executes an in-memory index cycle, immediately updating the avatar's equipped "
        "slot and triggering an instantaneous ASCII visual re-render reflecting the new item's color and silhouette."
    )
    add_body(
        "• Style Harmony & Clash Resolution: When requested, the StyleCoordinator analyzes the active combination against heuristic rules: "
        "color temperature compatibility, stylistic alignment (e.g., Casual vs. Formal), and seasonal suitability. It returns a normalized "
        "harmony score (0–100) along with constructive suggestions if conflicting patterns are identified."
    )
    add_body(
        "• Outfit Validation & MySQL Database Migration Architecture: Prior to saving, the DressingRoom verifies that essential slots "
        "are equipped. The user inputs an occasion tag, and the outfit is appended to the user's lookbook. Currently, the storage engine writes "
        "data atomically to local files; however, data access is decoupled via repository interfaces specifically designed to transition from local file "
        "persistence to a centralized MySQL relational database in subsequent releases, ensuring multi-user support, ACID transactions, and scalability."
    )

    doc.save(output_filename)
    print(f"Combined document successfully created: {output_filename}")

if __name__ == '__main__':
    create_combined_document("Application_Design_Virtual_Wardrobe.docx")
