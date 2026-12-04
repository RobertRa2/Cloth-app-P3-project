import matplotlib.pyplot as plt
import matplotlib.patches as patches

def draw_class_diagram(output_path):
    # Generous figure size and explicit coordinate margins so nothing is clipped
    fig, ax = plt.subplots(figsize=(6.2, 5.5), dpi=300)
    ax.set_xlim(0, 100)
    ax.set_ylim(0, 100)
    ax.axis('off')

    box_edge = '#111111'
    bg_color = '#ffffff'
    line_width = 1.3
    font_name = 'sans-serif'

    def draw_uml_box(x, top_y, w, h_head, h_body, title, attributes):
        # Header box
        head_rect = patches.Rectangle((x, top_y - h_head), w, h_head, 
                                      linewidth=line_width, edgecolor=box_edge, facecolor=bg_color)
        ax.add_patch(head_rect)
        ax.text(x + w / 2, top_y - h_head / 2, title, ha='center', va='center', 
                fontsize=9.5, fontweight='bold', fontfamily=font_name, color='#111111')

        # Body box
        body_rect = patches.Rectangle((x, top_y - h_head - h_body), w, h_body, 
                                      linewidth=line_width, edgecolor=box_edge, facecolor=bg_color)
        ax.add_patch(body_rect)

        # Attribute text inside body
        n = len(attributes)
        step = h_body / (n + 1)
        for i, attr in enumerate(attributes):
            attr_y = (top_y - h_head) - step * (i + 1)
            ax.text(x + 2, attr_y, attr, ha='left', va='center', 
                    fontsize=8.5, fontfamily=font_name, color='#222222')
            
        return (x, top_y - h_head - h_body, w, h_head + h_body)

    # 1. UserAvatar (top-left: x=10, top_y=95)
    avatar_attrs = ['+avatarName', '+skinTone', '+bodyType', '+heightCm']
    draw_uml_box(10, 95, 34, 7, 20, 'UserAvatar', avatar_attrs)

    # 2. ClothingItem (top-right: x=56, top_y=95)
    clothing_attrs = ['+id', '+name', '+category', '+color', '+style', '+season', '+imagePath']
    draw_uml_box(56, 95, 34, 7, 27, 'ClothingItem', clothing_attrs)

    # 3. Outfit (middle: x=33, top_y=58)
    outfit_attrs = ['+name', '+occasion', '+isFavorite', '+items']
    draw_uml_box(33, 58, 34, 7, 20, 'Outfit', outfit_attrs)

    # 4. Wardrobe (bottom: x=33, top_y=24)
    wardrobe_attrs = ['+ownerName', '+allClothes', '+savedOutfits']
    draw_uml_box(33, 24, 34, 7, 16, 'Wardrobe', wardrobe_attrs)

    # --- Connectors & Multiplicities ---
    # UserAvatar (bottom center: 27, 68) -> Outfit (left side: 33, 48)
    ax.plot([27, 27, 33], [68, 48, 48], color='black', lw=line_width)
    ax.annotate('', xy=(33, 48), xytext=(27, 48),
                arrowprops=dict(arrowstyle="->", color="black", lw=line_width))
    ax.text(28.5, 66, '1', fontsize=8.5, fontweight='bold', fontfamily=font_name)
    ax.text(30.5, 49.5, '1', fontsize=8.5, fontweight='bold', fontfamily=font_name)

    # ClothingItem (bottom center: 73, 61) -> Outfit (right side: 67, 48)
    ax.plot([73, 73, 67], [61, 48, 48], color='black', lw=line_width)
    ax.annotate('', xy=(67, 48), xytext=(73, 48),
                arrowprops=dict(arrowstyle="->", color="black", lw=line_width))
    ax.text(74.5, 59, '1..*', fontsize=8.5, fontweight='bold', fontfamily=font_name)
    ax.text(68.5, 49.5, '1', fontsize=8.5, fontweight='bold', fontfamily=font_name)

    # Outfit (bottom center: 50, 31) -> Wardrobe (top center: 50, 24)
    ax.plot([50, 50], [31, 24], color='black', lw=line_width)
    ax.annotate('', xy=(50, 24), xytext=(50, 31),
                arrowprops=dict(arrowstyle="->", color="black", lw=line_width))
    ax.text(51.5, 29, '1..*', fontsize=8.5, fontweight='bold', fontfamily=font_name)
    ax.text(51.5, 25, '1', fontsize=8.5, fontweight='bold', fontfamily=font_name)

    # Save with tight padding but margin preserved
    plt.tight_layout(pad=1.5)
    plt.savefig(output_path, bbox_inches='tight', pad_inches=0.15, dpi=300)
    plt.close()
    print("Class diagram regenerated:", output_path)

def draw_flow_diagram(output_path):
    fig, ax = plt.subplots(figsize=(6.5, 6.2), dpi=300)
    ax.set_xlim(0, 100)
    ax.set_ylim(-2, 102)
    ax.axis('off')

    line_width = 1.3
    font_name = 'sans-serif'

    def draw_actor(x, y, label):
        # Head
        circle = patches.Circle((x, y), radius=2.4, edgecolor='#a855f7', facecolor='#ffffff', lw=1.5)
        ax.add_patch(circle)
        # Body
        ax.plot([x, x], [y - 2.4, y - 6.2], color='#a855f7', lw=1.5)
        # Arms
        ax.plot([x - 3.2, x + 3.2], [y - 4.2, y - 4.2], color='#a855f7', lw=1.5)
        # Legs
        ax.plot([x, x - 2.8], [y - 6.2, y - 9.5], color='#a855f7', lw=1.5)
        ax.plot([x, x + 2.8], [y - 6.2, y - 9.5], color='#a855f7', lw=1.5)
        # Label below
        ax.text(x, y - 12.8, label, ha='center', va='center', fontsize=9, fontweight='bold', fontfamily=font_name)

    def draw_lifeline_box(x, y, w, h, text, bg_color, border_color):
        rect = patches.FancyBboxPatch((x - w/2, y - h/2), w, h,
                                      boxstyle="round,pad=0.3,rounding_size=2",
                                      linewidth=1.2, edgecolor=border_color, facecolor=bg_color)
        ax.add_patch(rect)
        ax.text(x, y, text, ha='center', va='center', fontsize=9, fontweight='bold', fontfamily=font_name)

    # --- Top Headers (y around 92) ---
    draw_actor(18, 92, 'User')
    draw_lifeline_box(52, 88, 24, 6.8, 'Dressing Room', '#d0f8f2', '#26a69a')
    draw_lifeline_box(84, 88, 22, 6.8, 'Avatar & DB', '#ffe0cc', '#e67e22')

    # Lifelines vertical lines
    ax.plot([18, 18], [78, 20], color='#444444', lw=line_width)
    ax.plot([52, 52], [84, 20], color='#444444', lw=line_width)
    ax.plot([84, 84], [84, 20], color='#444444', lw=line_width)

    # Sequence Messages
    steps = [
        (72, 18, 52, 'Swipe Category (Next/Prev)', False),
        (63, 52, 84, 'Equip item on Avatar', False),
        (54, 84, 52, 'Updated visual look', True),
        (45, 18, 52, 'Check Style Harmony', False),
        (37, 52, 18, 'Score (80/100) & Advice', True),
        (29, 18, 52, 'Save Current Outfit', False),
        (22, 52, 84, 'Persist Outfit to File', False)
    ]

    for y, x1, x2, label, is_dashed in steps:
        linestyle = '--' if is_dashed else '-'
        ax.plot([x1, x2], [y, y], color='#111111', lw=line_width, linestyle=linestyle)
        dx = 1.6 if x2 > x1 else -1.6
        ax.annotate('', xy=(x2, y), xytext=(x2 - dx, y),
                    arrowprops=dict(arrowstyle="-|>", color="#111111", lw=line_width, mutation_scale=9))
        mid_x = (x1 + x2) / 2
        ax.text(mid_x, y + 1.8, label, ha='center', va='bottom', fontsize=8, fontfamily=font_name)

    # --- Bottom Footers (y around 16) ---
    draw_actor(18, 16, 'User')
    draw_lifeline_box(52, 16, 24, 6.8, 'Dressing Room', '#d0f8f2', '#26a69a')
    draw_lifeline_box(84, 16, 22, 6.8, 'Avatar & DB', '#ffe0cc', '#e67e22')

    plt.tight_layout(pad=1.5)
    plt.savefig(output_path, bbox_inches='tight', pad_inches=0.15, dpi=300)
    plt.close()
    print("Flow diagram regenerated:", output_path)

if __name__ == '__main__':
    draw_class_diagram('scratch/class_diagram.png')
    draw_flow_diagram('scratch/flow_diagram.png')
