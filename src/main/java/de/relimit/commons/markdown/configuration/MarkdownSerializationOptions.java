package de.relimit.commons.markdown.configuration;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import de.relimit.commons.markdown.Fences;
import de.relimit.commons.markdown.MarkdownSerializable;
import de.relimit.commons.markdown.MarkdownSerializationException;
import de.relimit.commons.markdown.blockelement.admonition.Admonition;
import de.relimit.commons.markdown.blockelement.admonition.Display;
import de.relimit.commons.markdown.blockelement.admonition.Expansion;
import de.relimit.commons.markdown.blockelement.admonition.Type;
import de.relimit.commons.markdown.blockelement.codeblock.CodeBlock;
import de.relimit.commons.markdown.blockelement.codeblock.CodeBlockLanguage;
import de.relimit.commons.markdown.blockelement.heading.Heading;
import de.relimit.commons.markdown.blockelement.heading.HeadingStyle;
import de.relimit.commons.markdown.blockelement.rule.HorizontalRule;
import de.relimit.commons.markdown.blockelement.rule.HorizontalRuleCharacter;
import de.relimit.commons.markdown.blockelement.table.Alignment;
import de.relimit.commons.markdown.blockelement.table.Table;
import de.relimit.commons.markdown.blockelement.table.TableCell;
import de.relimit.commons.markdown.converter.ConfigurableEscaper;
import de.relimit.commons.markdown.converter.Escaper;
import de.relimit.commons.markdown.converter.Stringifier;
import de.relimit.commons.markdown.format.MarkdownFeature;
import de.relimit.commons.markdown.format.RenderingResult;
import de.relimit.commons.markdown.format.RenderingWarning;
import de.relimit.commons.markdown.format.TargetFormat;
import de.relimit.commons.markdown.format.TargetFormats;
import de.relimit.commons.markdown.format.UnsupportedFeaturePolicy;
import de.relimit.commons.markdown.span.AbstractHyperLink;
import de.relimit.commons.markdown.span.textual.Code;
import de.relimit.commons.markdown.span.textual.PlainText;
import de.relimit.commons.markdown.span.textual.Textual;
import de.relimit.commons.markdown.util.Args;

public class MarkdownSerializationOptions {

	public static final MarkdownSerializationOptions DEFAULT_OPTIONS = new MarkdownSerializationOptions();

	private TargetFormat targetFormat = TargetFormats.DEFAULT;
	private UnsupportedFeaturePolicy policy = UnsupportedFeaturePolicy.FALLBACK;
	private Boolean inlineHtml;

	private record SerializationContext(boolean tableCell, boolean nestedBlock, Consumer<RenderingWarning> warnings) {
	}

	private SerializationContext context = new SerializationContext(false, false, warning -> {
	});

	private Stringifier<Object> serializer;

	private Escaper escaper;

	private String lineSeparator;

	private String tableCellLineSeparator;

	private CodeBlockLanguage defaultCodeBlockLangauge;

	private Fences codeFences;

	private HorizontalRuleCharacter defaultHorizontalRuleCharacter;

	private Alignment defaultTableCellAlignment;

	private HeadingStyle defaultHeadingStyle;

	private Type defaultAdmonitionType;

	private Expansion defaultAdmonitionExpansion;

	private Display defaultAdmonitionDisplay;

	public MarkdownSerializationOptions() {
		this.serializer = Stringifier.DEFAULT_SERIALIZER;
		this.escaper = Escaper.ESCAPE_MARKDOWN;
		this.lineSeparator = System.lineSeparator();
		this.tableCellLineSeparator = TableCell.DEFAULT_TABLE_CELL_LINE_SEPARATOR;
		this.defaultCodeBlockLangauge = CodeBlock.DEFAULT_LANGUAGE;
		this.codeFences = Code.DEFAULT_FENCES;
		this.defaultHorizontalRuleCharacter = HorizontalRule.DEFAULT_CHARACTER;
		this.defaultTableCellAlignment = Table.DEFAULT_ALIGNMENT;
		this.defaultHeadingStyle = Heading.DEFAULT_HEADING_STYLE;
		this.defaultAdmonitionType = Admonition.DEFAULT_TYPE;
		this.defaultAdmonitionExpansion = Admonition.DEFAULT_EXPANSION;
		this.defaultAdmonitionDisplay = Admonition.DEFAULT_DISPLAY;
	}

	/**
	 * Copy constructor for shallow copy. The serializer in particular is not
	 * cloned. So be careful augmenting the serializer of the copy on the fly.
	 * It will change the original serializer.
	 *
	 * @param template
	 */
	public MarkdownSerializationOptions(final MarkdownSerializationOptions template) {
		targetFormat = template.targetFormat;
		policy = template.policy;
		inlineHtml = template.inlineHtml;
		context = template.context;
		setSerializer(template.getSerializer());
		setEscaper(template.getEscaper());
		setLineSeparator(template.getLineSeparator());
		setTableCellLineSeparator(template.getTableCellLineSeparator());
		setDefaultCodeBlockLangauge(template.getDefaultCodeBlockLangauge());
		setCodeFences(template.getCodeFences());
		setDefaultHorizontalRuleCharacter(template.getDefaultHorizontalRuleCharacter());
		setDefaultTableCellAlignment(template.getDefaultTableCellAlignment());
		setDefaultHeadingStyle(template.getDefaultHeadingStyle());
		setDefaultAdmonitionType(template.getDefaultAdmonitionType());
		setDefaultAdmonitionExpansion(template.getDefaultAdmonitionExpansion());
		setDefaultAdmonitionDisplay(template.getDefaultAdmonitionDisplay());
	}

	public MarkdownSerializationOptions copy() {
		return new MarkdownSerializationOptions(this);
	}

	public TargetFormat getTargetFormat() {
		return targetFormat;
	}

	public void setTargetFormat(final TargetFormat targetFormat) {
		this.targetFormat = Args.notNull(targetFormat, "Target format");
	}

	public UnsupportedFeaturePolicy getUnsupportedFeaturePolicy() {
		return policy;
	}

	public void setUnsupportedFeaturePolicy(final UnsupportedFeaturePolicy policy) {
		this.policy = Args.notNull(policy, "Unsupported feature policy");
	}

	public void setInlineHtml(final boolean allowed) {
		inlineHtml = allowed;
	}

	public boolean allowsInlineHtml() {
		return inlineHtml != null ? inlineHtml : targetFormat.supports(MarkdownFeature.INLINE_HTML);
	}

	public boolean isTableCell() {
		return context.tableCell();
	}

	public MarkdownSerializationOptions forTableCell() {
		final MarkdownSerializationOptions scoped = copy();
		scoped.context = new SerializationContext(true, isNestedBlock(), context.warnings());
		return scoped;
	}

	public boolean isNestedBlock() {
		return context.nestedBlock();
	}

	public MarkdownSerializationOptions forNestedBlock() {
		if (isNestedBlock()) {
			return this;
		}
		final MarkdownSerializationOptions scoped = copy();
		scoped.context = new SerializationContext(isTableCell(), true, context.warnings());
		return scoped;
	}

	public RenderingResult render(final MarkdownSerializable element) throws MarkdownSerializationException {
		final List<RenderingWarning> diagnostics = new ArrayList<>();
		final MarkdownSerializationOptions scoped = copy();
		scoped.context = new SerializationContext(false, false, diagnostics::add);
		return new RenderingResult(element.serialize(scoped), diagnostics);
	}

	/**
	 * True when the caller should substitute the indicated portable
	 * representation.
	 */
	public boolean useFallback(final MarkdownFeature feature, final String substitute)
			throws MarkdownSerializationException {
		final String message = targetFormat.getName() + " cannot represent " + feature;
		if (policy == UnsupportedFeaturePolicy.STRICT) {
			throw new MarkdownSerializationException(message);
		}
		// An explicit ban on generated HTML also applies in passthrough mode.
		final boolean fallback = policy == UnsupportedFeaturePolicy.FALLBACK
				|| (feature == MarkdownFeature.INLINE_HTML && Boolean.FALSE.equals(inlineHtml));
		context.warnings().accept(new RenderingWarning(feature,
				message + (fallback ? ". Using " + substitute + "." : ". Passing the original syntax through.")));
		return fallback;
	}

	public Stringifier<Object> getSerializer() {
		return serializer;
	}

	public void setSerializer(final Stringifier<Object> plainTextSerializer) {
		this.serializer = Args.notNull(plainTextSerializer, "plainTextSerializer");
	}

	public Escaper getEscaper() {
		return escaper;
	}

	public void setEscaper(final Escaper escaper) {
		this.escaper = Args.notNull(escaper, "escaper");
	}

	public String getLineSeparator() {
		return lineSeparator;
	}

	public void setLineSeparator(final String lineSeparator) {
		this.lineSeparator = Args.notNull(lineSeparator, "lineSeparator");
	}

	public String getTableCellLineSeparator() {
		return tableCellLineSeparator;
	}

	public void setTableCellLineSeparator(final String tableCellLineSeparator) {
		this.tableCellLineSeparator = Args.notNull(tableCellLineSeparator, "tableCellLineSeparator");
	}

	public CodeBlockLanguage getDefaultCodeBlockLangauge() {
		return defaultCodeBlockLangauge;
	}

	public void setDefaultCodeBlockLangauge(final CodeBlockLanguage defaultCodeBlockLangauge) {
		this.defaultCodeBlockLangauge = Args.notNull(defaultCodeBlockLangauge, "defaultCodeBlockLangauge");
	}

	public Fences getCodeFences() {
		return codeFences;
	}

	public void setCodeFences(final Fences codeFences) {
		this.codeFences = Args.notNull(codeFences, "codeFences");
	}

	public HorizontalRuleCharacter getDefaultHorizontalRuleCharacter() {
		return defaultHorizontalRuleCharacter;
	}

	public void setDefaultHorizontalRuleCharacter(final HorizontalRuleCharacter defaultHorizontalRuleCharacter) {
		this.defaultHorizontalRuleCharacter = Args.notNull(defaultHorizontalRuleCharacter,
				"defaultHorizontalRuleCharacter");
	}

	public Alignment getDefaultTableCellAlignment() {
		return defaultTableCellAlignment;
	}

	public void setDefaultTableCellAlignment(final Alignment defaultTableCellAlignment) {
		this.defaultTableCellAlignment = Args.notNull(defaultTableCellAlignment, "defaultTableCellAlignment");
	}

	public HeadingStyle getDefaultHeadingStyle() {
		return defaultHeadingStyle;
	}

	public void setDefaultHeadingStyle(final HeadingStyle defaultHeadingStyle) {
		this.defaultHeadingStyle = Args.notNull(defaultHeadingStyle, "defaultHeadingStyle");
	}

	public Type getDefaultAdmonitionType() {
		return defaultAdmonitionType;
	}

	public void setDefaultAdmonitionType(final Type defaultAdmonitionType) {
		this.defaultAdmonitionType = Args.notNull(defaultAdmonitionType, "defaultAdmonitionType");
	}

	public Expansion getDefaultAdmonitionExpansion() {
		return defaultAdmonitionExpansion;
	}

	public void setDefaultAdmonitionExpansion(final Expansion defaultAdmonitionExpansion) {
		this.defaultAdmonitionExpansion = Args.notNull(defaultAdmonitionExpansion, "defaultAdmonitionExpansion");
	}

	public Display getDefaultAdmonitionDisplay() {
		return defaultAdmonitionDisplay;
	}

	public void setDefaultAdmonitionDisplay(final Display defaultAdmonitionDisplay) {
		this.defaultAdmonitionDisplay = Args.notNull(defaultAdmonitionDisplay, "defaultAdmonitionDisplay");
	}

	/**
	 * Convenience method that performs serialization and escaping in one go.
	 * The options are passed through all calls to
	 * {@link MarkdownSerializable#serialize(MarkdownSerializationOptions)} so
	 * this method is conveniently available where it is needed.
	 *
	 * @param element
	 * @return
	 * @throws MarkdownSerializationException
	 */
	public String stringify(final Textual element) throws MarkdownSerializationException {
		final Object stringifyable = element.getStringifyable();
		final String text = getSerializer().stringify(element, stringifyable);
		if (targetFormat == TargetFormats.DEFAULT) {
			return getEscaper().escape(element, stringifyable, text);
		}
		final Escaper effective = getEscaper() instanceof ConfigurableEscaper configured
				? configured.forElement(element)
				: getEscaper();
		if (effective == Escaper.ESCAPE_MARKDOWN
				&& (element instanceof PlainText || element instanceof AbstractHyperLink)) {
			return targetFormat.escapeText(element, text, isTableCell());
		}
		return effective.escape(element, stringifyable, text);
	}
}
