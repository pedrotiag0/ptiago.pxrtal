package ptiago.pxrtal.project.validation;

import java.io.IOException;
import java.io.StringReader;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.Set;

import javax.xml.XMLConstants;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParserFactory;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;

import org.xml.sax.Attributes;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

/** An SVG image without the obvious ways to run code. StickerResponse stops the browser from running the rest. */
@Constraint(validatedBy = SafeSvg.Validator.class)
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface SafeSvg {

	String message() default "must be an SVG image without scripts";

	Class<?>[] groups() default {};

	Class<? extends Payload>[] payload() default {};

	class Validator implements ConstraintValidator<SafeSvg, String> {

		@Override
		public boolean isValid(String svg, ConstraintValidatorContext context) {
			if (svg == null) {
				return true;
			}
			try {
				var parsers = SAXParserFactory.newInstance();
				parsers.setNamespaceAware(true);
				parsers.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
				// Without a DOCTYPE, the file cannot make the parser read other files or addresses
				parsers.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
				parsers.newSAXParser().parse(new InputSource(new StringReader(svg)), new Checks());
				return true;
			}
			catch (SAXException ex) {
				return false;
			}
			catch (ParserConfigurationException | IOException ex) {
				throw new IllegalStateException(ex);
			}
		}

	}

	class Checks extends DefaultHandler {

		private static final Set<String> FORBIDDEN = Set.of("script", "foreignobject");

		private boolean root = true;

		@Override
		public void startElement(String uri, String name, String qualifiedName, Attributes attributes)
				throws SAXException {
			if (root && !(uri.equals("http://www.w3.org/2000/svg") && name.equals("svg"))) {
				throw new SAXException("Not an SVG");
			}
			root = false;
			if (FORBIDDEN.contains(name.toLowerCase())) {
				throw new SAXException("Forbidden element");
			}
			for (int i = 0; i < attributes.getLength(); i++) {
				if (attributes.getLocalName(i).toLowerCase().startsWith("on")) {
					throw new SAXException("Forbidden attribute");
				}
			}
		}

	}

}
