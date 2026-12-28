package kz.visuals;

public class Module {
	public final String id, title, category;
	public final String[] variants;
	public boolean enabled;
	public int variant;

	Module(String id, String title, String category, boolean enabled, int variant, String... variants) {
		this.id = id;
		this.title = title;
		this.category = category;
		this.enabled = enabled;
		this.variant = variant;
		this.variants = variants;
	}

	public String variantName() {
		return variants.length == 0 ? "" : variants[variant];
	}
}
