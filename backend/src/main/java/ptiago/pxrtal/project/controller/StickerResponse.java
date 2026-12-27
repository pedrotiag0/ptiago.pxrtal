package ptiago.pxrtal.project.controller;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Optional;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

final class StickerResponse {

	private static final MediaType SVG = new MediaType("image", "svg+xml", StandardCharsets.UTF_8);

	private StickerResponse() {
	}

	/** The page adds the hash to the address, so a changed sticker is never served from the cache. */
	static ResponseEntity<String> of(Optional<String> sticker) {
		return ResponseEntity.ok()
			.contentType(SVG)
			// Opened on its own, an SVG is a page of this site, so nothing in it may run
			.header("Content-Security-Policy", "default-src 'none'; style-src 'unsafe-inline'; sandbox")
			.cacheControl(CacheControl.maxAge(Duration.ofDays(365)).cachePrivate())
			.body(sticker.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)));
	}

}
