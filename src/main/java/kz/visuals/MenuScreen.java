package kz.visuals;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import java.util.List;

public class MenuScreen extends Screen {
	private static final String[] TABS = {"Косметика", "Визуал", "HUD", "Разное"};
	private static final int W = 380, H = 232, CARD_W = 118, CARD_H = 40;
	private static int tab;

	public MenuScreen() {
		super(Text.literal("Visuals"));
	}

	private List<Module> modules() {
		return Config.ALL.stream().filter(m -> m.category.equals(TABS[tab])).toList();
	}

	@Override
	public boolean shouldPause() {
		return false;
	}

	@Override
	protected void init() {
		Skins.reload();
	}

	@Override
	public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
		int left = (width - W) / 2, top = (height - H) / 2;
		ctx.fill(left, top, left + W, top + H, 0xE0121218);
		ctx.fill(left, top, left + W, top + 2, Config.color(Config.OUTLINE));
		ctx.drawTextWithShadow(textRenderer, "VISUALS", left + 8, top + 9, 0xFFFFFFFF);

		for (int i = 0; i < TABS.length; i++) {
			int x = left + 70 + i * 76;
			boolean hover = inside(mouseX, mouseY, x, top + 5, 72, 17);
			ctx.fill(x, top + 5, x + 72, top + 22, i == tab ? 0xFF3A6DF0 : hover ? 0xFF34343F : 0xFF22222B);
			centered(ctx, TABS[i], x + 36, top + 10, 0xFFFFFFFF);
		}

		List<Module> list = modules();
		for (int i = 0; i < list.size(); i++) {
			Module m = list.get(i);
			int x = left + 8 + (i % 3) * (CARD_W + 5), y = top + 28 + (i / 3) * (CARD_H + 5);
			boolean hover = inside(mouseX, mouseY, x, y, CARD_W, CARD_H);
			ctx.fill(x, y, x + CARD_W, y + CARD_H, hover ? 0xFF2E2E3A : 0xFF1E1E27);
			ctx.fill(x, y + CARD_H - 3, x + CARD_W, y + CARD_H, m.enabled ? 0xFF2ECC71 : 0xFFC0392B);
			centered(ctx, m.title, x + CARD_W / 2, y + 7, 0xFFFFFFFF);
			String line = m.variants.length > 0 ? "< " + m.variantName() + " >" : (m.enabled ? "ВКЛ" : "ВЫКЛ");
			centered(ctx, line, x + CARD_W / 2, y + 22, 0xFF9AA0B4);
		}
		centered(ctx, "ЛКМ: вкл/выкл    ПКМ: выбрать вариант    Косметика видна по F5", width / 2, top + H - 12, 0xFF9AA0B4);
	}

	@Override
	public boolean mouseClicked(Click click, boolean doubled) {
		int left = (width - W) / 2, top = (height - H) / 2;
		double mx = click.x(), my = click.y();
		for (int i = 0; i < TABS.length; i++) {
			if (inside(mx, my, left + 70 + i * 76, top + 5, 72, 17)) {
				tab = i;
				return true;
			}
		}
		List<Module> list = modules();
		for (int i = 0; i < list.size(); i++) {
			Module m = list.get(i);
			if (!inside(mx, my, left + 8 + (i % 3) * (CARD_W + 5), top + 28 + (i / 3) * (CARD_H + 5), CARD_W, CARD_H)) continue;
			if (click.button() == 1 && m.variants.length > 0) {
				m.variant = (m.variant + 1) % m.variants.length;
				m.enabled = true;
			} else {
				m.enabled = !m.enabled;
				if (m == Config.SPRINT && !m.enabled && client != null) client.options.sprintKey.setPressed(false);
			}
			Config.save();
			return true;
		}
		return super.mouseClicked(click, doubled);
	}

	private void centered(DrawContext ctx, String text, int x, int y, int color) {
		ctx.drawTextWithShadow(textRenderer, text, x - textRenderer.getWidth(text) / 2, y, color);
	}

	private static boolean inside(double mx, double my, int x, int y, int w, int h) {
		return mx >= x && mx < x + w && my >= y && my < y + h;
	}
}
