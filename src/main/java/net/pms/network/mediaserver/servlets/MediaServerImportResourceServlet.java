package net.pms.network.mediaserver.servlets;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import net.pms.network.HttpServletHelper;
import net.pms.store.MediaScanner;
import net.pms.store.MediaStoreIds;
import org.apache.commons.lang3.StringUtils;
import org.eclipse.jetty.util.IO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@WebServlet(name = "MEDIA SERVER IMPORT RESOURCE", urlPatterns = { "/import" }, displayName = "Media Server Import Resource Servlet")
public class MediaServerImportResourceServlet extends HttpServletHelper {

	private static final long serialVersionUID = 1L;

	private static final Logger LOGGER = LoggerFactory.getLogger(MediaServerImportResourceServlet.class.getName());

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		//FIXME : this is disabled by default as it allow anomymous devices to write/delete/replace medias on the disks.
		//Common users do not allow this, it is a security breach.
		if (!CONFIGURATION.isAnonymousDevicesWrite()) {
			LOGGER.warn("Anonymous devices cannot write on disk.");
			resp.sendError(HttpServletResponse.SC_FORBIDDEN);
			return;
		}

		resp.setContentType("text/plain");
		resp.setCharacterEncoding("utf-8");

		String id = req.getParameter("id");

		if (StringUtils.isBlank(id)) {
			resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing resource id");
			return;
		}
		String filename = MediaStoreIds.getMediaStoreNameForId(id);
		if (filename == null) {
			resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Resource not found");
			return;
		}
		var parts = req.getParts();
		if (parts.size() != 1) {
			resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Expected one file");
			return;
		}
		Part part = parts.iterator().next();
		File inFile = File.createTempFile("ums", "import");
		try {
			try (InputStream input = part.getInputStream(); FileOutputStream output = new FileOutputStream(inFile)) {
				IO.copy(input, output);
			}
			if (Files.size(inFile.toPath()) != part.getSize()) {
				resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Uploaded file size does not match");
				return;
			}
			File outFile = new File(filename);
			IO.copy(inFile, outFile);
			LOGGER.info("Resource id {} imported/updated at {}", id, outFile.getAbsolutePath());
			MediaScanner.backgroundScanFileOrFolder(outFile.getParentFile().getAbsolutePath());
		} catch (IOException | RuntimeException e) {
			LOGGER.error("StoreResource upload error", e);
			resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Resource import failed");
			return;
		} finally {
			Files.deleteIfExists(inFile.toPath());
		}

		LOGGER.debug("finished updating resource.");
	}
}
