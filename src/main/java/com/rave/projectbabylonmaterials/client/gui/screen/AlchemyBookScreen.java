package com.rave.projectbabylonmaterials.client.gui.screen;

import com.rave.projectbabylonmaterials.ProjectBabylonMaterials;
import com.rave.projectbabylonmaterials.client.gui.screen.AlchemyBookContent.CollectionPage;
import com.rave.projectbabylonmaterials.client.gui.screen.AlchemyBookContent.RecipeIcon;
import com.rave.projectbabylonmaterials.client.gui.screen.AlchemyBookContent.Section;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

public final class AlchemyBookScreen extends Screen {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            ProjectBabylonMaterials.MODID, "textures/gui/container/alchemy_book.png");
    private static final ResourceLocation BACK_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            ProjectBabylonMaterials.MODID, "textures/gui/container/alchemy_book_back.png");
    private static final int BOOK_TEXTURE_WIDTH = 173;
    private static final float BOOK_LAYOUT_SCALE = 1.5F;
    private static final int TEXTURE_WIDTH = 208;
    private static final int TEXTURE_HEIGHT = 139;
    private static final int ARROW_SIZE = 19;
    private static final int ARROW_DRAW_SIZE = 15;
    private static final int BACK_X = -21;
    private static final int PREVIOUS_X = 22;
    private static final int NEXT_X = 97;
    private static final int ARROW_Y = 164;
    private static final int INDEX_X = 22;
    private static final int INDEX_WIDTH = 90;
    private static final int ROWS = 6;
    private static final int ROW_Y = 41;
    private static final int ROW_HEIGHT = 18;
    private static final int DETAIL_X = 149;
    private static final int DETAIL_WIDTH = 89;
    private static final int DETAIL_Y = 67;
    private static final float BODY_TEXT_SCALE = 0.75F;
    private static final int LINE_HEIGHT = 10;
    private static final int DETAIL_HEIGHT = 107;
    private static final int DETAIL_ICON_GAP = 19;
    private static final int RECIPE_CELL = 20;
    private static final int RECIPE_TILE = 18;
    private static final int RECIPE_COLUMNS = DETAIL_WIDTH / RECIPE_CELL;
    private static final int RECIPE_GRID_GAP = 5;
    private static final int TILE_WIDTH = 90;
    private static final int TILE_HEIGHT = 17;
    private static final int COLLECTION_HEIGHT = 23;
    private static final int INK = 0x392D23;
    private static final int HEADING = 0x765030;
    private static final Section[] SECTIONS = Section.values();

    private final AlchemyBookContent content;
    private final List<CollectionPage> collectionPages;
    private final Component collectionProgress;
    private final List<ItemStack> sectionIcons = Arrays.stream(SECTIONS).map(Section::icon).toList();
    private Section section;
    private CollectionPage collectionPage;
    private List<ItemStack> entries = List.of();
    private List<DetailRow> details = List.of();
    private List<RecipeIcon> plantUses = List.of();
    private int detailHeight;
    private List<FormattedCharSequence> introduction = List.of();
    private int selected;
    private int page;
    private int detailScroll;
    private float scaleX;
    private float scaleY;
    private float left;
    private float top;

    private AlchemyBookScreen(AlchemyBookContent content) {
        super(AlchemyBookContent.text("title"));
        this.content = content;
        this.collectionPages = content.collectionPages();
        this.collectionProgress = AlchemyBookContent.text("collection_progress",
                collectionPages.stream().mapToInt(entry -> entry.entries().size()).sum(),
                collectionPages.stream().mapToInt(CollectionPage::total).sum());
    }

    public static void open(Set<ResourceLocation> discoveries) {
        Minecraft client = Minecraft.getInstance();
        if (client.level != null) {
            client.setScreen(new AlchemyBookScreen(new AlchemyBookContent(client.level, discoveries)));
        }
    }

    @Override
    protected void init() {
        var window = minecraft.getWindow();
        int pixelWidth = window.getWidth();
        int pixelHeight = window.getHeight();
        int zoom = Math.max(1, Math.min(pixelWidth / (BOOK_TEXTURE_WIDTH + 44), pixelHeight / (TEXTURE_HEIGHT + 12)));
        float guiPerPixelX = (float) width / pixelWidth;
        float guiPerPixelY = (float) height / pixelHeight;
        scaleX = zoom * guiPerPixelX / BOOK_LAYOUT_SCALE;
        scaleY = zoom * guiPerPixelY / BOOK_LAYOUT_SCALE;
        left = ((pixelWidth - BOOK_TEXTURE_WIDTH * zoom) / 2) * guiPerPixelX;
        top = ((pixelHeight - TEXTURE_HEIGHT * zoom) / 2) * guiPerPixelY;
        introduction = font.split(AlchemyBookContent.text("intro"), bodyWidth(INDEX_WIDTH));
    }

    private void selectSection(Section next) {
        section = next;
        collectionPage = null;
        entries = content.items(next);
        page = 0;
        select(0);
    }

    private boolean isCollectionOverview() {
        return section == Section.COLLECTION && collectionPage == null;
    }

    private void selectCollectionPage(CollectionPage next) {
        collectionPage = next;
        entries = next.entries();
        page = 0;
        select(0);
    }

    private void select(int index) {
        selected = index;
        detailScroll = 0;
        detailHeight = 0;
        plantUses = List.of();
        var wrapped = new ArrayList<DetailRow>();
        if (index >= 0 && index < entries.size()) {
            ItemStack stack = entries.get(index);
            Section detailSection = collectionPage == null ? section : collectionPage.group().detailSection();
            for (var paragraph : content.describe(detailSection, stack)) {
                boolean hasIcon = !paragraph.icon().isEmpty();
                var lines = font.split(paragraph.text(), bodyWidth(DETAIL_WIDTH - (hasIcon ? DETAIL_ICON_GAP : 0)));
                int height = Math.max(lines.size() * LINE_HEIGHT, hasIcon ? 18 : LINE_HEIGHT);
                wrapped.add(new DetailRow(lines, paragraph.heading() ? HEADING : INK, paragraph.icon(), height));
                detailHeight += height;
            }
            plantUses = content.plantUses(stack);
            if (!plantUses.isEmpty()) {
                detailHeight += RECIPE_GRID_GAP + ((plantUses.size() + RECIPE_COLUMNS - 1) / RECIPE_COLUMNS) * RECIPE_CELL;
            }
        }
        details = wrapped;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        float x = (mouseX - left) / scaleX;
        float y = (mouseY - top) / scaleY;
        var pose = graphics.pose();
        pose.pushPose();
        pose.translate(left, top, 0.0F);
        pose.scale(scaleX, scaleY, 1.0F);
        drawBook(graphics);
        Component heading = section == null ? title : collectionPage == null ? section.title() : collectionPage.group().title();
        drawCenteredLabel(graphics, heading, Math.round(BOOK_TEXTURE_WIDTH * BOOK_LAYOUT_SCALE / 2), 9, 0xF5D99A);
        Section hovered = null;
        RecipeIcon hoveredRecipe = null;
        if (section == null) {
            hovered = drawHome(graphics, x, y);
        } else if (isCollectionOverview()) {
            drawCollectionOverview(graphics, x, y);
        } else {
            drawIndex(graphics, x, y);
            hoveredRecipe = drawDetails(graphics, x, y);
            if (page > 0) {
                drawArrow(graphics, PREVIOUS_X, true, overArrow(x, y, PREVIOUS_X));
            }
            if (page + 1 < pages()) {
                drawArrow(graphics, NEXT_X, false, overArrow(x, y, NEXT_X));
            }
        }
        boolean backHovered = overArrow(x, y, BACK_X);
        drawArrow(graphics, BACK_X, true, backHovered);
        pose.popPose();
        if (hovered != null) {
            graphics.renderTooltip(font, hovered.title(), mouseX, mouseY);
        } else if (hoveredRecipe != null) {
            if (hoveredRecipe.unlocked()) {
                graphics.renderTooltip(font, hoveredRecipe.stack(), mouseX, mouseY);
            } else {
                graphics.renderTooltip(font, AlchemyBookContent.text("unknown_decoction"), mouseX, mouseY);
            }
        } else if (backHovered) {
            graphics.renderTooltip(font, AlchemyBookContent.text(
                    section == null ? "close" : collectionPage != null ? "collection" : "home"), mouseX, mouseY);
        }
    }

    private void drawBook(GuiGraphics graphics) {
        var pose = graphics.pose();
        pose.pushPose();
        pose.scale(BOOK_LAYOUT_SCALE, BOOK_LAYOUT_SCALE, 1.0F);
        graphics.blit(TEXTURE, 0, 0, 0, 0, BOOK_TEXTURE_WIDTH, TEXTURE_HEIGHT, TEXTURE_WIDTH, TEXTURE_HEIGHT);
        pose.popPose();
    }

    private Section drawHome(GuiGraphics graphics, float mouseX, float mouseY) {
        graphics.drawString(font, AlchemyBookContent.text("welcome"), INDEX_X, ROW_Y, HEADING, false);
        for (int i = 0; i < introduction.size(); i++) {
            drawBodyText(graphics, introduction.get(i), INDEX_X, 56 + i * LINE_HEIGHT, INK);
        }
        Section hovered = null;
        for (Section entry : SECTIONS) {
            int x = tileX(entry);
            int y = tileY(entry);
            boolean highlighted = overTile(entry, mouseX, mouseY);
            if (highlighted) {
                hovered = entry;
            }
            drawTile(graphics, x, y, sectionIcons.get(entry.ordinal()), entry.label(),
                    entry == Section.COLLECTION ? collectionProgress : null, highlighted);
        }
        return hovered;
    }

    private void drawCollectionOverview(GuiGraphics graphics, float mouseX, float mouseY) {
        graphics.drawString(font, AlchemyBookContent.text("collection"), INDEX_X, ROW_Y, HEADING, false);
        drawBodyText(graphics, collectionProgress.getVisualOrderText(), INDEX_X, 55, INK);
        int textY = 70;
        for (var line : font.split(AlchemyBookContent.text("collection_intro"), bodyWidth(INDEX_WIDTH))) {
            drawBodyText(graphics, line, INDEX_X, textY, INK);
            textY += LINE_HEIGHT;
        }
        for (int i = 0; i < collectionPages.size(); i++) {
            CollectionPage entry = collectionPages.get(i);
            int y = collectionTileY(i);
            drawTile(graphics, DETAIL_X, y, sectionIcons.get(entry.group().detailSection().ordinal()),
                    entry.group().title(), entry.progress(),
                    inside(mouseX, mouseY, DETAIL_X, y, TILE_WIDTH, COLLECTION_HEIGHT));
        }
    }

    private void drawTile(GuiGraphics graphics, int x, int y, ItemStack icon, Component label, Component progress,
                          boolean highlighted) {
        int height = progress == null ? TILE_HEIGHT : COLLECTION_HEIGHT;
        graphics.fill(x, y, x + TILE_WIDTH, y + height, highlighted ? 0xFF927842 : 0xFFA8997A);
        graphics.fill(x + 1, y + 1, x + TILE_WIDTH - 1, y + height - 1,
                highlighted ? 0xFFE5D4A8 : 0xFFEDE5CE);
        var pose = graphics.pose();
        pose.pushPose();
        pose.translate(x + 4, y + (height - 12) / 2, 0);
        pose.scale(0.75F, 0.75F, 1.0F);
        graphics.renderItem(icon, 0, 0);
        pose.popPose();
        drawBodyText(graphics, label.getVisualOrderText(), x + 20, y + (progress == null ? 5 : 4), INK);
        if (progress != null) {
            drawBodyText(graphics, progress.getVisualOrderText(), x + 20, y + 13, HEADING);
        }
    }

    private static int collectionTileY(int index) {
        return ROW_Y + index * 26;
    }

    private void drawCenteredLabel(GuiGraphics graphics, Component label, int x, int y, int color) {
        graphics.drawString(font, label, x - font.width(label) / 2, y, color, false);
    }

    private static int bodyWidth(int width) {
        return (int) (width / BODY_TEXT_SCALE);
    }

    private void drawBodyText(GuiGraphics graphics, FormattedCharSequence text, int x, int y, int color) {
        var pose = graphics.pose();
        pose.pushPose();
        pose.translate(x, y, 0);
        pose.scale(BODY_TEXT_SCALE, BODY_TEXT_SCALE, 1.0F);
        graphics.drawString(font, text, 0, 0, color, false);
        pose.popPose();
    }

    private static int tileX(Section section) {
        return section == Section.COLLECTION || section == Section.PHILOSOPHER_STONE ? INDEX_X : DETAIL_X;
    }

    private static int tileY(Section section) {
        return switch (section) {
            case COLLECTION -> 145;
            case PHILOSOPHER_STONE -> 121;
            default -> ROW_Y + section.ordinal() * 22;
        };
    }

    private static boolean overTile(Section section, double x, double y) {
        int height = section == Section.COLLECTION ? COLLECTION_HEIGHT : TILE_HEIGHT;
        return inside(x, y, tileX(section), tileY(section), TILE_WIDTH, height);
    }

    private void drawIndex(GuiGraphics graphics, float mouseX, float mouseY) {
        for (int row = 0; row < ROWS; row++) {
            int index = page * ROWS + row;
            if (index >= entries.size()) {
                break;
            }
            int y = ROW_Y + row * ROW_HEIGHT;
            if (index == selected || inside(mouseX, mouseY, INDEX_X, y, INDEX_WIDTH, ROW_HEIGHT)) {
                graphics.fill(INDEX_X, y, INDEX_X + INDEX_WIDTH, y + ROW_HEIGHT - 1,
                        index == selected ? 0xFFCFBD90 : 0xFFE2D6B6);
            }
            ItemStack stack = entries.get(index);
            boolean unlocked = content.isUnlocked(stack);
            if (unlocked) {
                graphics.renderItem(stack, INDEX_X + 2, y + 1);
            } else {
                drawBodyText(graphics, Component.literal("?").getVisualOrderText(), INDEX_X + 8, y + 5, HEADING);
            }
            String name = unlocked ? stack.getHoverName().getString() : AlchemyBookContent.text("locked").getString();
            int nameWidth = bodyWidth(INDEX_WIDTH - 22);
            if (font.width(name) > nameWidth) {
                name = font.plainSubstrByWidth(name, nameWidth - font.width("...")) + "...";
            }
            drawBodyText(graphics, Component.literal(name).getVisualOrderText(), INDEX_X + 20, y + 5, INK);
        }
        String pageText = (page + 1) + " / " + pages();
        drawBodyText(graphics, Component.literal(pageText).getVisualOrderText(),
                INDEX_X + INDEX_WIDTH / 2 - Math.round(font.width(pageText) * BODY_TEXT_SCALE / 2), ARROW_Y + 4, HEADING);
    }

    private RecipeIcon drawDetails(GuiGraphics graphics, float mouseX, float mouseY) {
        if (entries.isEmpty()) {
            if (section == Section.COLLECTION) {
                var hint = font.split(AlchemyBookContent.text("collection_category_empty"), bodyWidth(DETAIL_WIDTH));
                for (int i = 0; i < hint.size(); i++) {
                    drawBodyText(graphics, hint.get(i), DETAIL_X, ROW_Y + i * LINE_HEIGHT, INK);
                }
            }
            return null;
        }
        ItemStack stack = entries.get(selected);
        var name = List.<FormattedCharSequence>of();
        if (content.isUnlocked(stack)) {
            graphics.renderItem(stack, DETAIL_X, 42);
            name = font.split(stack.getHoverName(), bodyWidth(DETAIL_WIDTH - DETAIL_ICON_GAP));
        } else {
            drawBodyText(graphics, Component.literal("?").getVisualOrderText(), DETAIL_X + 6, 46, HEADING);
        }
        for (int i = 0; i < Math.min(name.size(), 3); i++) {
            drawBodyText(graphics, name.get(i), DETAIL_X + DETAIL_ICON_GAP, ROW_Y + i * 8, INK);
        }
        graphics.fill(DETAIL_X, 63, DETAIL_X + DETAIL_WIDTH, 64, 0xFFA8997A);
        int bottom = DETAIL_Y + DETAIL_HEIGHT;
        graphics.enableScissor(Math.round(left + DETAIL_X * scaleX), Math.round(top + DETAIL_Y * scaleY),
                Math.round(left + (DETAIL_X + DETAIL_WIDTH) * scaleX), Math.round(top + bottom * scaleY));
        int y = DETAIL_Y - detailScroll;
        for (DetailRow row : details) {
            if (y >= bottom) {
                break;
            }
            if (y + row.height() > DETAIL_Y) {
                drawDetailRow(graphics, row, y);
            }
            y += row.height();
        }
        RecipeIcon hoveredRecipe = drawPlantUses(graphics, y + RECIPE_GRID_GAP, mouseX, mouseY);
        graphics.disableScissor();
        if (maxDetailScroll() > 0) {
            int thumbHeight = Math.max(6, DETAIL_HEIGHT * DETAIL_HEIGHT / detailHeight);
            int thumbTop = DETAIL_Y + (DETAIL_HEIGHT - thumbHeight) * detailScroll / maxDetailScroll();
            int barX = DETAIL_X + DETAIL_WIDTH + 2;
            graphics.fill(barX, DETAIL_Y, barX + 1, bottom, 0xFFD8CCAC);
            graphics.fill(barX, thumbTop, barX + 1, thumbTop + thumbHeight, 0xFF917647);
        }
        return hoveredRecipe;
    }

    private RecipeIcon drawPlantUses(GuiGraphics graphics, int topY, float mouseX, float mouseY) {
        RecipeIcon hovered = null;
        int bottom = DETAIL_Y + DETAIL_HEIGHT;
        for (int i = 0; i < plantUses.size(); i++) {
            int y = topY + i / RECIPE_COLUMNS * RECIPE_CELL;
            if (y >= bottom) {
                break;
            }
            if (y + RECIPE_TILE <= DETAIL_Y) {
                continue;
            }
            int x = DETAIL_X + i % RECIPE_COLUMNS * RECIPE_CELL;
            RecipeIcon icon = plantUses.get(i);
            boolean highlighted = mouseY >= DETAIL_Y && mouseY < bottom
                    && inside(mouseX, mouseY, x, y, RECIPE_TILE, RECIPE_TILE);
            if (highlighted) {
                hovered = icon;
            }
            graphics.fill(x, y, x + RECIPE_TILE, y + RECIPE_TILE, highlighted ? 0xFF927842 : 0xFFA8997A);
            graphics.fill(x + 1, y + 1, x + RECIPE_TILE - 1, y + RECIPE_TILE - 1,
                    highlighted ? 0xFFE5D4A8 : 0xFFEDE5CE);
            if (icon.unlocked()) {
                graphics.renderItem(icon.stack(), x + 1, y + 1);
            } else {
                graphics.setColor(0.0F, 0.0F, 0.0F, 0.65F);
                try {
                    graphics.renderItem(icon.stack(), x + 1, y + 1);
                    graphics.flush();
                } finally {
                    graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
                }
            }
        }
        return hovered;
    }

    private void drawDetailRow(GuiGraphics graphics, DetailRow row, int y) {
        int x = DETAIL_X;
        if (!row.icon().isEmpty()) {
            graphics.renderItem(row.icon(), x, y + (row.height() - 16) / 2);
            x += DETAIL_ICON_GAP;
        }
        int textY = y + (row.height() - row.lines().size() * LINE_HEIGHT) / 2;
        for (var line : row.lines()) {
            drawBodyText(graphics, line, x, textY, row.color());
            textY += LINE_HEIGHT;
        }
    }

    private void drawArrow(GuiGraphics graphics, int x, boolean leftArrow, boolean hovered) {
        int frameSize = ARROW_SIZE + 2;
        int frameDrawSize = ARROW_DRAW_SIZE + 2;
        if (leftArrow) {
            graphics.blit(BACK_TEXTURE, x - 1, ARROW_Y - 1, frameDrawSize, frameDrawSize, 0, hovered ? frameSize : 0,
                    frameSize, frameSize, frameSize, frameSize * 2);
        } else if (hovered) {
            graphics.blit(TEXTURE, x - 1, ARROW_Y - 1, frameDrawSize, frameDrawSize, 175, 93, frameSize, frameSize,
                    TEXTURE_WIDTH, TEXTURE_HEIGHT);
        } else {
            graphics.blit(TEXTURE, x, ARROW_Y, ARROW_DRAW_SIZE, ARROW_DRAW_SIZE, 176, 117, ARROW_SIZE, ARROW_SIZE,
                    TEXTURE_WIDTH, TEXTURE_HEIGHT);
        }
    }

    private static boolean overArrow(double x, double y, int arrowX) {
        return inside(x, y, arrowX, ARROW_Y, ARROW_DRAW_SIZE, ARROW_DRAW_SIZE);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) {
            return super.mouseClicked(mouseX, mouseY, button);
        }
        double x = (mouseX - left) / scaleX;
        double y = (mouseY - top) / scaleY;
        if (overArrow(x, y, BACK_X)) {
            return back();
        }
        if (section == null) {
            for (Section entry : SECTIONS) {
                if (overTile(entry, x, y)) {
                    selectSection(entry);
                    return true;
                }
            }
            return super.mouseClicked(mouseX, mouseY, button);
        }
        if (isCollectionOverview()) {
            for (int i = 0; i < collectionPages.size(); i++) {
                if (inside(x, y, DETAIL_X, collectionTileY(i), TILE_WIDTH, COLLECTION_HEIGHT)) {
                    selectCollectionPage(collectionPages.get(i));
                    return true;
                }
            }
            return super.mouseClicked(mouseX, mouseY, button);
        }
        if (overArrow(x, y, PREVIOUS_X)) {
            return turnPage(-1);
        }
        if (overArrow(x, y, NEXT_X)) {
            return turnPage(1);
        }
        if (inside(x, y, INDEX_X, ROW_Y, INDEX_WIDTH, ROWS * ROW_HEIGHT)) {
            int index = page * ROWS + (int) (y - ROW_Y) / ROW_HEIGHT;
            if (index < entries.size()) {
                select(index);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (section == null || isCollectionOverview()) {
            return super.mouseScrolled(mouseX, mouseY, delta);
        }
        double x = (mouseX - left) / scaleX;
        double y = (mouseY - top) / scaleY;
        if (delta != 0 && inside(x, y, DETAIL_X, DETAIL_Y, DETAIL_WIDTH + 4, DETAIL_HEIGHT)) {
            scrollDetails(delta > 0 ? -2 * LINE_HEIGHT : 2 * LINE_HEIGHT);
            return true;
        }
        if (delta != 0 && inside(x, y, INDEX_X, ROW_Y, INDEX_WIDTH, ROWS * ROW_HEIGHT)) {
            return turnPage(delta > 0 ? -1 : 1);
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (section == null) {
            int index = keyCode - GLFW.GLFW_KEY_1;
            if (index >= 0 && index < SECTIONS.length) {
                selectSection(SECTIONS[index]);
                return true;
            }
            return super.keyPressed(keyCode, scanCode, modifiers);
        }
        if (isCollectionOverview()) {
            int index = keyCode - GLFW.GLFW_KEY_1;
            if (index >= 0 && index < collectionPages.size()) {
                selectCollectionPage(collectionPages.get(index));
                return true;
            }
        }
        return switch (keyCode) {
            case GLFW.GLFW_KEY_LEFT -> turnPage(-1);
            case GLFW.GLFW_KEY_RIGHT -> turnPage(1);
            case GLFW.GLFW_KEY_PAGE_UP -> scrollDetails(-DETAIL_HEIGHT);
            case GLFW.GLFW_KEY_PAGE_DOWN -> scrollDetails(DETAIL_HEIGHT);
            case GLFW.GLFW_KEY_UP -> moveSelection(-1);
            case GLFW.GLFW_KEY_DOWN -> moveSelection(1);
            case GLFW.GLFW_KEY_BACKSPACE, GLFW.GLFW_KEY_ESCAPE -> back();
            default -> super.keyPressed(keyCode, scanCode, modifiers);
        };
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private boolean back() {
        if (section == null) {
            onClose();
        } else if (collectionPage != null) {
            selectSection(Section.COLLECTION);
        } else {
            section = null;
        }
        return true;
    }

    private boolean turnPage(int change) {
        int target = Mth.clamp(page + change, 0, pages() - 1);
        if (target == page) {
            return false;
        }
        page = target;
        select(page * ROWS);
        return true;
    }

    private boolean moveSelection(int change) {
        if (entries.isEmpty()) {
            return false;
        }
        int target = Mth.clamp(selected + change, 0, entries.size() - 1);
        if (target == selected) {
            return false;
        }
        page = target / ROWS;
        select(target);
        return true;
    }

    private boolean scrollDetails(int change) {
        int target = Mth.clamp(detailScroll + change, 0, maxDetailScroll());
        if (target == detailScroll) {
            return false;
        }
        detailScroll = target;
        return true;
    }

    private int pages() {
        return Math.max(1, (entries.size() + ROWS - 1) / ROWS);
    }

    private int maxDetailScroll() {
        return Math.max(0, detailHeight - DETAIL_HEIGHT);
    }

    private static boolean inside(double x, double y, int left, int top, int width, int height) {
        return x >= left && x < left + width && y >= top && y < top + height;
    }

    private record DetailRow(List<FormattedCharSequence> lines, int color, ItemStack icon, int height) {
    }
}
