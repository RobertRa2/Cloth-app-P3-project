import matplotlib.pyplot as plt
import matplotlib.patches as patches

def draw_combined_class_diagram(output_path):
    fig, ax = plt.subplots(figsize=(6.8, 5.2), dpi=300)
    ax.set_xlim(0, 100)
    ax.set_ylim(-4, 104)
    ax.axis('off')

    box_edge = '#1E3A8A'   # Deep Navy border
    header_bg = '#EFF6FF'  # Light soft blue header
    body_bg = '#FFFFFF'    # Clean white body
    line_width = 1.2
    font_sans = 'DejaVu Sans'

    def draw_uml_class(x, top_y, w, h_head, h_body, title, members):
        header_rect = patches.FancyBboxPatch(
            (x, top_y - h_head), w, h_head,
            boxstyle="square,pad=0.0",
            linewidth=line_width, edgecolor=box_edge, facecolor=header_bg
        )
        ax.add_patch(header_rect)
        ax.text(x + w / 2, top_y - h_head / 2, title, ha='center', va='center',
                fontsize=9.2, fontweight='bold', fontfamily=font_sans, color='#0F172A')

        body_rect = patches.FancyBboxPatch(
            (x, top_y - h_head - h_body), w, h_body,
            boxstyle="square,pad=0.0",
            linewidth=line_width, edgecolor=box_edge, facecolor=body_bg
        )
        ax.add_patch(body_rect)

        n = len(members)
        step = h_body / (n + 1)
        for i, m in enumerate(members):
            m_y = (top_y - h_head) - step * (i + 1)
            ax.text(x + 1.8, m_y, m, ha='left', va='center',
                    fontsize=8.0, fontfamily=font_sans, color='#1E293B')

    # 1. UserAvatar (Top-Left)
    avatar_members = [
        '+avatarName: String',
        '+skinTone: String',
        '+bodyType: String',
        '+heightCm: int',
        '+equippedSlots: Map',
        '+equipItem(cat, item)',
        '+renderPreview(): String'
    ]
    draw_uml_class(8, 100, 38, 6.5, 26, 'UserAvatar', avatar_members)

    # 2. ClothingItem (Top-Right)
    clothing_members = [
        '+id: String',
        '+name: String',
        '+category: Category',
        '+color: String',
        '+style: String',
        '+season: String',
        '+imagePath: String',
        '+matchesSeason(s): bool'
    ]
    draw_uml_class(54, 100, 38, 6.5, 26, 'ClothingItem', clothing_members)

    # 3. Outfit (Middle-Center)
    outfit_members = [
        '+name: String',
        '+occasion: String',
        '+isFavorite: boolean',
        '+items: List<ClothingItem>',
        '+calculateHarmony(): int',
        '+addItem(item): void'
    ]
    draw_uml_class(31, 60, 38, 6.5, 23, 'Outfit', outfit_members)

    # 4. Wardrobe (Bottom-Center)
    wardrobe_members = [
        '+ownerName: String',
        '+allClothes: List<ClothingItem>',
        '+savedOutfits: List<Outfit>',
        '+filterByCategory(c): List',
        '+saveToFile(): void'
    ]
    draw_uml_class(31, 23, 38, 6.5, 19, 'Wardrobe', wardrobe_members)

    # Connections & Multiplicities
    ax.plot([27, 27, 31], [67.5, 48, 48], color='#1E3A8A', lw=line_width)
    ax.annotate('', xy=(31, 48), xytext=(27, 48),
                arrowprops=dict(arrowstyle="->", color="#1E3A8A", lw=line_width))
    ax.text(28.5, 65, '1', fontsize=8, fontweight='bold', color='#1E40AF', fontfamily=font_sans)
    ax.text(28.5, 49.5, '1', fontsize=8, fontweight='bold', color='#1E40AF', fontfamily=font_sans)

    ax.plot([73, 73, 69], [67.5, 48, 48], color='#1E3A8A', lw=line_width)
    ax.annotate('', xy=(69, 48), xytext=(73, 48),
                arrowprops=dict(arrowstyle="->", color="#1E3A8A", lw=line_width))
    ax.text(74.5, 65, '1..*', fontsize=8, fontweight='bold', color='#1E40AF', fontfamily=font_sans)
    ax.text(70.5, 49.5, '1', fontsize=8, fontweight='bold', color='#1E40AF', fontfamily=font_sans)

    ax.plot([50, 50], [30.5, 23], color='#1E3A8A', lw=line_width)
    ax.annotate('', xy=(50, 23), xytext=(50, 30.5),
                arrowprops=dict(arrowstyle="->", color="#1E3A8A", lw=line_width))
    ax.text(51.5, 28.5, '1..*', fontsize=8, fontweight='bold', color='#1E40AF', fontfamily=font_sans)
    ax.text(51.5, 24.5, '1', fontsize=8, fontweight='bold', color='#1E40AF', fontfamily=font_sans)

    plt.tight_layout(pad=1.2)
    plt.savefig(output_path, bbox_inches='tight', pad_inches=0.15, dpi=300)
    plt.close()
    print("Combined Class Diagram generated:", output_path)

def draw_combined_sequence_diagram(output_path):
    fig, ax = plt.subplots(figsize=(7.5, 6.0), dpi=300)
    ax.set_xlim(0, 100)
    ax.set_ylim(-3, 103)
    ax.axis('off')

    line_width = 1.2
    font_sans = 'DejaVu Sans'

    participants = [
        ('User (Client)', 11),
        ('DressingRoomUI', 31),
        ('UserAvatar', 51),
        ('StyleCoordinator', 71),
        ('Storage (File / MySQL)', 89)
    ]

    box_w = 17
    box_h = 7.0
    top_y = 94
    lifeline_bottom_y = 2

    # Draw Participant Header Boxes
    for name, x in participants:
        h_box = patches.FancyBboxPatch(
            (x - box_w/2, top_y - box_h/2), box_w, box_h,
            boxstyle="round,pad=0.2,rounding_size=2.0",
            linewidth=1.0, edgecolor='#1E3A8A', facecolor='#1E40AF'
        )
        ax.add_patch(h_box)
        # Font size adjusted slightly for 2-line/longer titles
        f_sz = 6.8 if len(name) > 16 else 7.6
        ax.text(x, top_y, name, ha='center', va='center', fontsize=f_sz, fontweight='bold', color='#FFFFFF', fontfamily=font_sans)

        # Lifeline (vertical dashed line)
        ax.plot([x, x], [top_y - box_h/2, lifeline_bottom_y], color='#94A3B8', lw=1.1, linestyle='--')

    # Sequence Messages
    steps = [
        (83, 11, 31, '1. Swipe Category (NEXT / PREV)', False),
        (73, 31, 51, '2. equipSlot(category, nextItem)', False),
        (63, 51, 31, '3. renderAvatar(equippedSlots)', True),
        (53, 11, 31, '4. Check Style Harmony', False),
        (43, 31, 71, '5. evaluateHarmony(activeOutfit)', False),
        (33, 71, 31, '6. Harmony Score (85/100) & Advice', True),
        (23, 11, 31, '7. Save Current Outfit (Name, Occasion)', False),
        (13, 31, 89, '8. persistWardrobeAndOutfits()', False),
        (4,  89, 11, '9. 200 OK (Outfit Saved to Lookbook)', True)
    ]

    for y, x1, x2, label, is_return in steps:
        linestyle = '--' if is_return else '-'
        line_color = '#2563EB' if is_return else '#0F172A'
        ax.plot([x1, x2], [y, y], color=line_color, lw=line_width, linestyle=linestyle)

        # Arrow head
        dx = 1.4 if x2 > x1 else -1.4
        ax.annotate('', xy=(x2, y), xytext=(x2 - dx, y),
                    arrowprops=dict(arrowstyle="-|>", color=line_color, lw=line_width, mutation_scale=8.5))

        # Text label
        mid_x = (x1 + x2) / 2
        ax.text(mid_x, y + 1.2, label, ha='center', va='bottom',
                fontsize=7.4, fontweight='bold' if not is_return else 'normal',
                color='#0F172A' if not is_return else '#1E40AF', fontfamily=font_sans,
                bbox=dict(boxstyle='square,pad=0.15', facecolor='#FFFFFF', edgecolor='none'))

    plt.tight_layout(pad=1.2)
    plt.savefig(output_path, bbox_inches='tight', pad_inches=0.15, dpi=300)
    plt.close()
    print("Combined Sequence Diagram generated:", output_path)

if __name__ == '__main__':
    draw_combined_class_diagram('scratch/combined_class_diagram.png')
    draw_combined_sequence_diagram('scratch/combined_sequence_diagram.png')
