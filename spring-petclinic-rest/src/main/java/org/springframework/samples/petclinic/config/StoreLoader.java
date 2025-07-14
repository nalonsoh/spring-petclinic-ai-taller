package org.springframework.samples.petclinic.config;

import java.io.IOException;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.ExtractedTextFormatter;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

@Component
class StoreLoader {

	private static final Logger log = LoggerFactory.getLogger(StoreLoader.class);
	
	public StoreLoader(
			@Value("classpath:openapi.yml") Resource jsonApiResource,
			@Qualifier("vectorStore") VectorStore vectorStore,
			@Value("classpath:doc/UserManual.pdf") Resource pdfResource) throws IOException {
		super();
		this.loadAPIStore(jsonApiResource, vectorStore);
		this.loadManual(pdfResource, vectorStore);
	}

	private void loadAPIStore(Resource jsonApiResource, VectorStore vectorStore) throws IOException {
		log.info("Cargando info de API en BDD de Spring AI...");
		log.info("Resource: {}", jsonApiResource.getURI());

		TextReader reader = new TextReader(jsonApiResource);
		List<Document> documents = reader.get();
		log.info("{} documentos encontrados.", documents.size());
		
		List<Document> chunks = splitDocuments(documents);
		
		vectorStore.add(chunks);
		
		log.info("Carga de info de API completada.");
	}

	private void loadManual(Resource pdfResource, VectorStore vectorStore) {
		log.info("Cargando manual en BDD de Spring AI...");

		var config = PdfDocumentReaderConfig.builder()
				.withPageExtractedTextFormatter(new ExtractedTextFormatter.Builder().build()).build();

		var pdfReader = new PagePdfDocumentReader(pdfResource, config);
		var textSplitter = new TokenTextSplitter();

		vectorStore.add(textSplitter.apply(pdfReader.get()));
		log.info("Carga manual completada.");
	}
	
	private List<Document> splitDocuments(List<Document> documents) {
		final var textSplitter = new TokenTextSplitter(
				800 * 8,// defaultChunkSize: The target size of each text chunk in tokens
				350, 	// minChunkSizeChars: The minimum size of each text chunk in characters
				5, 		// minChunkLengthToEmbed: Discard chunks shorter than this
				10000, 	// maxNumChunks: The maximum number of chunks to generate from a text
				true 	//keepSeparator
			);
		
		List<Document> chunks = textSplitter.apply(documents);
		log.info("{} fragmentos creados.", chunks.size());
		
		return chunks;
	}
}
