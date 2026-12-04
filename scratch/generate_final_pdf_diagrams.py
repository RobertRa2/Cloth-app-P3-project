import matplotlib.pyplot as plt
import matplotlib.patches as patches

def draw_final_class_diagram(output_path):
    # Clean black-and-white Mermaid.js style UML Class Diagram matching the reference PDF
    fig, ax = plt.subplots(figsize=(6.8, 5.8), dpi=300)
    ax.set_xlim(0, 100)
    ax.set_ylim(-2, 102)
    ax.axis('off')

    box_edge = '#111111'
    bg_color = '#FFFFFF'
    line_width = 1.25
    font_name = 'sans-serif'

    def draw_uml_box(x, top_y, w, h_head, h_body, title, attributes):
        head_rect = patches.Rectangle(
            (x, top_y - h_head), w, h_head,
            linewidth=line_width, edgecolor=box_edge, facecolor=bg_color
        )
        ax.add_patch(head_rect)
        ax.text(x + w / 2, top_y - h_head / 2, title, ha='center', va='center',
                fontsize=9.2, fontweight='bold', fontfamily=font_name, color='#111111')

        body_rect = patches.Rectangle(
            (x, top_y - h_head - h_body), w, h_body,
            linewidth=line_width, edgecolor=box_edge, facecolor=bg_color
        )
        ax.add_patch(body_rect)

        n = len(attributes)
        step = h_body / (n + 1)
        for i, attr in enumerate(attributes):
            attr_y = (top_y - h_head) - step * (i + 1)
            ax.text(x + 2.0, attr_y, attr, ha='left', va='center',
                    fontsize=8.2, fontfamily=font_name, color='#222222')

    # 1. UserAccount (top-left)
    user_attrs = ['+id', '+username', '+passwordHash', '+role', '+email', '+createdAt']
    draw_uml_box(8, 97, 36, 6.8, 25, 'UserAccount', user_attrs)

    # 2. ClothingItem (top-right)
    item_attrs = ['+id', '+userId', '+name', '+category', '+color', '+style', '+season', '+imagePath']
    draw_uml_box(56, 97, 36, 6.8, 30, 'ClothingItem', item_attrs)

    # 3. UserAvatar (middle-left)
    avatar_attrs = ['+id', '+userId', '+avatarName', '+skinTone', '+bodyType', '+heightCm']
    draw_uml_box(8, 56, 36, 6.8, 23, 'UserAvatar', avatar_attrs)

    # 4. Outfit (middle-right)
    outfit_attrs = ['+id', '+userId', '+name', '+occasion', '+isFavorite', '+harmonyScore']
    draw_uml_box(56, 56, 36, 6.8, 23, 'Outfit', outfit_attrs)

    # 5. Wardrobe (bottom-center)
    wardrobe_attrs = ['+ownerName', '+allClothes', '+savedOutfits', '+favoriteOutfits']
    draw_uml_box(32, 23.5, 36, 6.5, 16.5, 'Wardrobe', wardrobe_attrs)

    # Connectors & Multiplicities
    # UserAccount (26, 65.2) -> UserAvatar (26, 56) [1 - 1]
    ax.plot([26, 26], [65.2, 56], color='black', lw=line_width)
    ax.annotate('', xy=(26, 56), xytext=(26, 65.2),
                arrowprops=dict(arrowstyle="->", color="black", lw=line_width))
    ax.text(27.5, 62.5, '1', fontsize=8.2, fontweight='bold', fontfamily=font_name)
    ax.text(27.5, 57.5, '1', fontsize=8.2, fontweight='bold', fontfamily=font_name)

    # UserAccount (44, 82) -> ClothingItem (56, 82) [1 - *]
    ax.plot([44, 56], [82, 82], color='black', lw=line_width)
    ax.annotate('', xy=(56, 82), xytext=(44, 82),
                arrowprops=dict(arrowstyle="->", color="black", lw=line_width))
    ax.text(45.5, 83.8, '1', fontsize=8.2, fontweight='bold', fontfamily=font_name)
    ax.text(53.0, 83.8, '*', fontsize=9.0, fontweight='bold', fontfamily=font_name)

    # ClothingItem (74, 60.2) -> Outfit (74, 56) [* - *]
    ax.plot([74, 74], [60.2, 56], color='black', lw=line_width)
    ax.text(75.5, 58.2, '*..*', fontsize=8.0, fontweight='bold', fontfamily=font_name)

    # UserAvatar (44, 41) -> Outfit (56, 41) [1 - 1]
    ax.plot([44, 56], [41, 41], color='black', lw=line_width)
    ax.annotate('', xy=(56, 41), xytext=(44, 41),
                arrowprops=dict(arrowstyle="->", color="black", lw=line_width))
    ax.text(45.5, 42.5, '1', fontsize=8.2, fontweight='bold', fontfamily=font_name)
    ax.text(53.0, 42.5, '1', fontsize=8.2, fontweight='bold', fontfamily=font_name)

    # Outfit (74, 26.2) -> Wardrobe (68, 12) [1..* - 1]
    ax.plot([74, 74, 68], [26.2, 12, 12], color='black', lw=line_width)
    ax.annotate('', xy=(68, 12), xytext=(74, 12),
                arrowprops=dict(arrowstyle="->", color="black", lw=line_width))
    ax.text(75.2, 23.0, '*', fontsize=9.0, fontweight='bold', fontfamily=font_name)
    ax.text(69.5, 13.5, '1', fontsize=8.2, fontweight='bold', fontfamily=font_name)

    plt.tight_layout(pad=1.2)
    plt.savefig(output_path, bbox_inches='tight', pad_inches=0.15, dpi=300)
    plt.close()
    print("Generated:", output_path)


def draw_final_flow_diagram(output_path):
    # Clean Mermaid.js Sequence Diagram matching Page 3 of the reference PDF
    fig, ax = plt.subplots(figsize=(6.8, 5.8), dpi=300)
    ax.set_xlim(0, 100)
    ax.set_ylim(-2, 102)
    ax.axis('off')

    line_width = 1.3
    font_name = 'sans-serif'

    def draw_actor(x, y, label):
        circle = patches.Circle((x, y), radius=2.3, edgecolor='#d946ef', facecolor='#ffffff', lw=1.5)
        ax.add_patch(circle)
        ax.plot([x, x], [y - 2.3, y - 6.0], color='#d946ef', lw=1.5)
        ax.plot([x - 3.0, x + 3.0], [y - 4.0, y - 4.0], color='#d946ef', lw=1.5)
        ax.plot([x, x - 2.6], [y - 6.0, y - 9.2], color='#d946ef', lw=1.5)
        ax.plot([x, x + 2.6], [y - 6.0, y - 9.2], color='#d946ef', lw=1.5)
        ax.text(x, y - 12.2, label, ha='center', va='center', fontsize=9, fontweight='bold', fontfamily=font_name)

    def draw_lifeline_box(x, y, w, h, text, bg_color, border_color):
        rect = patches.FancyBboxPatch((x - w/2, y - h/2), w, h,
                                      boxstyle="round,pad=0.3,rounding_size=2",
                                      linewidth=1.2, edgecolor=border_color, facecolor=bg_color)
        ax.add_patch(rect)
        ax.text(x, y, text, ha='center', va='center', fontsize=8.5, fontweight='bold', fontfamily=font_name)

    # Top Participants
    draw_actor(16, 94, 'Customer')
    draw_lifeline_box(50, 90, 25, 6.8, 'Socket Server\n(Threads)', '#d0f8f2', '#26a69a')
    draw_lifeline_box(84, 90, 21, 6.8, 'JDBC DB\n(SQL)', '#ffe0cc', '#e67e22')

    # Lifelines
    ax.plot([16, 16], [79, 17], color='#444444', lw=line_width)
    ax.plot([50, 50], [86, 17], color='#444444', lw=line_width)
    ax.plot([84, 84], [86, 17], color='#444444', lw=line_width)

    # Sequence Arrows
    steps = [
        (74, 16, 50, 'LOGIN (Username, Password)', False),
        (67, 50, 84, 'Authenticate & Load Items', False),
        (60, 84, 50, 'UserAccount + Clothes List', True),
        (52, 16, 50, 'FIND_BEST_OUTFITS (Threads)', False),
        (45, 50, 16, 'Ranked Matches & Harmony Score', True),
        (37, 16, 50, 'SAVE_OUTFIT (Outfit + Items)', False),
        (30, 50, 84, 'Insert Outfit Transaction', False),
        (24, 84, 50, 'Success (Committed)', True),
        (19, 50, 16, 'Confirmation (Score & Saved)', True)
    ]

    for y, x1, x2, label, is_dashed in steps:
        linestyle = '--' if is_dashed else '-'
        ax.plot([x1, x2], [y, y], color='#111111', lw=line_width, linestyle=linestyle)
        dx = 1.6 if x2 > x1 else -1.6
        ax.annotate('', xy=(x2, y), xytext=(x2 - dx, y),
                    arrowprops=dict(arrowstyle="-|>", color="#111111", lw=line_width, mutation_scale=9))
        mid_x = (x1 + x2) / 2
        ax.text(mid_x, y + 1.6, label, ha='center', va='bottom', fontsize=7.8, fontfamily=font_name,
                bbox=dict(boxstyle='square,pad=0.1', facecolor='#FFFFFF', edgecolor='none'))

    # Bottom Participants
    draw_actor(16, 13, 'Customer')
    draw_lifeline_box(50, 13, 25, 6.8, 'Socket Server\n(Threads)', '#d0f8f2', '#26a69a')
    draw_lifeline_box(84, 13, 21, 6.8, 'JDBC DB\n(SQL)', '#ffe0cc', '#e67e22')

    plt.tight_layout(pad=1.2)
    plt.savefig(output_path, bbox_inches='tight', pad_inches=0.15, dpi=300)
    plt.close()
    print("Generated:", output_path)


if __name__ == '__main__':
    draw_final_class_diagram('scratch/final_class_diagram.png')
    draw_final_flow_diagram('scratch/final_flow_diagram.png')
