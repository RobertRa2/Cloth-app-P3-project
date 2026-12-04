import matplotlib.pyplot as plt
import matplotlib.patches as patches

def draw_full_class_diagram(output_path):
    fig, ax = plt.subplots(figsize=(13.0, 9.5), dpi=300)
    ax.set_xlim(0, 100)
    ax.set_ylim(0, 100)
    ax.axis('off')

    box_edge = '#1E3A8A'      # Deep Navy
    header_bg_if = '#E0F2FE'  # Soft Sky Blue for Interfaces
    header_bg_cl = '#EFF6FF'  # Soft Blue for Classes
    header_bg_en = '#FEF3C7'  # Soft Amber for Enums
    body_bg = '#FFFFFF'
    line_width = 1.2
    font_sans = 'DejaVu Sans'

    def draw_uml_box(x, top_y, w, h_head, h_body, title, stereotype, members, is_interface=False, is_enum=False):
        # Header background
        bg = header_bg_if if is_interface else (header_bg_en if is_enum else header_bg_cl)
        
        # Header Box
        header_rect = patches.FancyBboxPatch(
            (x, top_y - h_head), w, h_head,
            boxstyle="square,pad=0.0",
            linewidth=line_width, edgecolor=box_edge, facecolor=bg
        )
        ax.add_patch(header_rect)

        # Title text
        if stereotype:
            ax.text(x + w / 2, top_y - h_head * 0.32, stereotype, ha='center', va='center',
                    fontsize=7.5, fontstyle='italic', fontfamily=font_sans, color='#1E40AF')
            ax.text(x + w / 2, top_y - h_head * 0.72, title, ha='center', va='center',
                    fontsize=8.8, fontweight='bold', fontfamily=font_sans, color='#0F172A')
        else:
            ax.text(x + w / 2, top_y - h_head / 2, title, ha='center', va='center',
                    fontsize=9.0, fontweight='bold', fontfamily=font_sans, color='#0F172A')

        # Body Box
        body_rect = patches.FancyBboxPatch(
            (x, top_y - h_head - h_body), w, h_body,
            boxstyle="square,pad=0.0",
            linewidth=line_width, edgecolor=box_edge, facecolor=body_bg
        )
        ax.add_patch(body_rect)

        # Members text
        n = len(members)
        step = h_body / (n + 1)
        for i, m in enumerate(members):
            m_y = (top_y - h_head) - step * (i + 1)
            color = '#1E40AF' if m.startswith('<<') else ('#047857' if m.startswith('+') else '#334155')
            ax.text(x + 1.2, m_y, m, ha='left', va='center',
                    fontsize=7.0, fontfamily=font_sans, color=color)

    # -------------------------------------------------------------
    # 1. TOP ROW: INTERFACES & ENUM
    # -------------------------------------------------------------
    # Wearable Interface
    wearable_m = [
        '+getId(): String',
        '+getName(): String',
        '+getCategory(): Category',
        '+getColor(): String',
        '+getStyle(): String',
        '+getSeason(): String',
        '+getImagePath(): String'
    ]
    draw_uml_box(4, 96, 27, 6.0, 16.5, 'Wearable', '<<interface>>', wearable_m, is_interface=True)

    # StyleCoordinator Interface
    coord_m = [
        '+arePiecesCompatible(p1, p2): bool',
        '+calculateOutfitHarmony(outfit): int',
        '+generateStyleAdvice(outfit): String'
    ]
    draw_uml_box(37, 96, 28, 6.0, 10.0, 'StyleCoordinator', '<<interface>>', coord_m, is_interface=True)

    # ClothingCategory Enum
    cat_m = [
        'TOP', 'BOTTOM', 'FOOTWEAR',
        'OUTERWEAR', 'ACCESSORY',
        '+getDescription(): String',
        '+fromString(text)$: Category'
    ]
    draw_uml_box(72, 96, 24, 6.0, 16.5, 'ClothingCategory', '<<enumeration>>', cat_m, is_enum=True)

    # -------------------------------------------------------------
    # 2. MIDDLE ROW: CORE DOMAIN MODELS
    # -------------------------------------------------------------
    # ClothingItem (implements Wearable)
    item_m = [
        '-id: String',
        '-name: String',
        '-category: ClothingCategory',
        '-color: String',
        '-style: String',
        '-season: String',
        '-imagePath: String',
        '+getId(): String',
        '+getName(): String',
        '+getImagePath(): String'
    ]
    draw_uml_box(4, 69, 27, 5.5, 23.0, 'ClothingItem', None, item_m)

    # Outfit (holds Wearable pieces)
    outfit_m = [
        '-name: String',
        '-occasion: String',
        '-isFavorite: boolean',
        '-items: Map<Category, Wearable>',
        '+putPiece(Wearable): void',
        '+getPiece(Category): Wearable',
        '+removePiece(Category): Wearable',
        '+hasEssentialPieces(): bool',
        '+getPieceCount(): int'
    ]
    draw_uml_box(37, 69, 28, 5.5, 22.0, 'Outfit', None, outfit_m)

    # UserAvatar
    avatar_m = [
        '-avatarName: String',
        '-skinTone: String',
        '-bodyType: String',
        '-heightCm: int',
        '-currentOutfit: Outfit',
        '+wearPiece(Wearable): void',
        '+renderAvatarView(): String',
        '+getCurrentOutfit(): Outfit'
    ]
    draw_uml_box(71, 69, 25, 5.5, 20.0, 'UserAvatar', None, avatar_m)

    # -------------------------------------------------------------
    # 3. BOTTOM ROW: SERVICES, STORAGE, PERSISTENCE
    # -------------------------------------------------------------
    # DressingRoom (implements StyleCoordinator)
    dress_m = [
        '-wardrobe: Wardrobe',
        '-avatar: UserAvatar',
        '-pointers: Map<Category, int>',
        '+swipeNext(Category): ClothingItem',
        '+swipePrevious(Category): Item',
        '+calculateOutfitHarmony(Outfit): int',
        '+generateStyleAdvice(Outfit): String',
        '+saveCurrentAvatarLook(...): void'
    ]
    draw_uml_box(4, 38, 30, 5.5, 20.5, 'DressingRoom', None, dress_m)

    # Wardrobe
    wardrobe_m = [
        '-ownerName: String',
        '-allClothes: List<ClothingItem>',
        '-categoryIndex: Map<Category, List>',
        '-savedOutfits: Map<String, Outfit>',
        '-favoriteOutfits: Set<Outfit>',
        '+addItem(ClothingItem): void',
        '+findItemById(String): Optional',
        '+getItemsByCategory(Cat): List',
        '+saveOutfit(Outfit): void'
    ]
    draw_uml_box(38, 38, 30, 5.5, 22.0, 'Wardrobe', None, wardrobe_m)

    # WardrobeFileStorage & Record
    storage_m = [
        '+saveToFile(w, a, path): void',
        '+loadFromFile(path): StorageResult',
        '----------------------------',
        '<<record>> StorageResult',
        '+wardrobe: Wardrobe',
        '+avatar: UserAvatar'
    ]
    draw_uml_box(72, 42, 24, 5.5, 17.0, 'WardrobeFileStorage', None, storage_m)

    # -------------------------------------------------------------
    # 4. LOWER BAR: CONFIGURATION & VALIDATION
    # -------------------------------------------------------------
    # InputValidator
    val_m = [
        '+validateMenuOption(raw, min, max)$: int',
        '+validateText(raw, field, min, max)$: String',
        '+validateCategory(raw)$: Category',
        '+validateImagePath(raw)$: String',
        '+validateHeight(raw)$: int'
    ]
    draw_uml_box(4, 11, 46, 5.0, 11.0, 'InputValidator', None, val_m)

    # AppConfiguration
    conf_m = [
        '-mode: AppMode',
        '-dataFilePath: String',
        '-configFilePath: String',
        '+initialize(args: String[]): void',
        '+loadConfigFile(path: String): void',
        '+getMode(): AppMode'
    ]
    draw_uml_box(53, 11, 43, 5.0, 11.0, 'AppConfiguration', None, conf_m)

    # -------------------------------------------------------------
    # 5. RELATIONSHIPS & ARROWS
    # -------------------------------------------------------------
    # Implements: Wearable <|.. ClothingItem
    ax.plot([17.5, 17.5], [73.5, 69], color='#1E40AF', lw=1.2, linestyle='--')
    ax.annotate('', xy=(17.5, 73.5), xytext=(17.5, 69),
                arrowprops=dict(arrowstyle="-|>", color='#1E40AF', lw=1.2, mutation_scale=9))
    ax.text(18.5, 71.5, 'implements', fontsize=6.8, fontstyle='italic', color='#1E40AF', fontfamily=font_sans)

    # Implements: StyleCoordinator <|.. DressingRoom
    ax.plot([51, 51, 19, 19], [80, 75, 75, 38], color='#1E40AF', lw=1.2, linestyle='--')
    ax.annotate('', xy=(51, 80), xytext=(51, 75),
                arrowprops=dict(arrowstyle="-|>", color='#1E40AF', lw=1.2, mutation_scale=9))
    ax.text(26, 76, 'implements', fontsize=6.8, fontstyle='italic', color='#1E40AF', fontfamily=font_sans)

    # Aggregation: ClothingItem -> ClothingCategory
    ax.plot([31, 72], [60, 80], color='#1E3A8A', lw=1.0)
    ax.text(49, 70, 'has category', fontsize=6.8, color='#334155', fontfamily=font_sans)

    # Association / Composition: Outfit -> Wearable
    ax.plot([37, 31], [58, 80], color='#1E3A8A', lw=1.0)
    ax.text(28, 77, '0..*', fontsize=7.2, fontweight='bold', color='#1E40AF', fontfamily=font_sans)

    # Composition: UserAvatar -> Outfit
    ax.plot([71, 65], [58, 58], color='#1E3A8A', lw=1.2)
    ax.annotate('', xy=(65, 58), xytext=(71, 58),
                arrowprops=dict(arrowstyle="->", color='#1E3A8A', lw=1.2))
    ax.text(66.5, 59.2, 'wears 1', fontsize=7.0, fontweight='bold', color='#1E40AF', fontfamily=font_sans)

    # Association: DressingRoom -> Wardrobe & Avatar
    ax.plot([34, 38], [27, 27], color='#1E3A8A', lw=1.2)
    ax.annotate('', xy=(38, 27), xytext=(34, 27),
                arrowprops=dict(arrowstyle="->", color='#1E3A8A', lw=1.2))
    ax.text(34.5, 28, 'manages', fontsize=6.8, color='#334155', fontfamily=font_sans)

    ax.plot([34, 36, 71], [35, 45, 52], color='#1E3A8A', lw=1.1)
    ax.annotate('', xy=(71, 52), xytext=(36, 45),
                arrowprops=dict(arrowstyle="->", color='#1E3A8A', lw=1.1))
    ax.text(46, 43, 'fits on avatar', fontsize=6.8, color='#334155', fontfamily=font_sans)

    # Association: Wardrobe -> ClothingItem & Outfit
    ax.plot([40, 20, 20], [38, 41, 46], color='#1E3A8A', lw=1.2)
    ax.annotate('', xy=(20, 46), xytext=(20, 41),
                arrowprops=dict(arrowstyle="->", color='#1E3A8A', lw=1.2))
    ax.text(21, 43, '1..*', fontsize=7.2, fontweight='bold', color='#1E40AF', fontfamily=font_sans)

    ax.plot([51, 51], [38, 47], color='#1E3A8A', lw=1.2)
    ax.annotate('', xy=(51, 47), xytext=(51, 38),
                arrowprops=dict(arrowstyle="->", color='#1E3A8A', lw=1.2))
    ax.text(52, 42, '0..*', fontsize=7.2, fontweight='bold', color='#1E40AF', fontfamily=font_sans)

    # Dependency: WardrobeFileStorage -> Wardrobe
    ax.plot([72, 68], [30, 30], color='#64748B', lw=1.0, linestyle=':')
    ax.text(68.5, 31, 'persists', fontsize=6.8, fontstyle='italic', color='#64748B', fontfamily=font_sans)

    plt.tight_layout(pad=1.0)
    plt.savefig(output_path, bbox_inches='tight', pad_inches=0.15, dpi=300)
    plt.close()
    print("Full Class Diagram successfully generated:", output_path)

if __name__ == '__main__':
    draw_full_class_diagram('scratch/full_class_diagram.png')
