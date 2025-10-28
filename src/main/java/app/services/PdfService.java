package app.services;

import app.model.User;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

@Service
@Slf4j
public class PdfService {
    private static final String FONT_PATH = "fonts/DejaVuSans.ttf";

    public byte[] generatePdf(User user) throws IOException {
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage();
            document.addPage(page);

            // шрифт
            InputStream fontStream;
            try {
                fontStream = new ClassPathResource(FONT_PATH).getInputStream();
            } catch (IOException e) {
                log.error("Шрифт не найден: {}", FONT_PATH, e);
                throw new IOException("Шрифт не найден по пути: " + FONT_PATH, e);
            }

            PDType0Font font = PDType0Font.load(document, fontStream);

            // соотношение заполненных полей
            try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
                contentStream.setFont(font, 16);
                contentStream.beginText();
                contentStream.newLineAtOffset(50, 750);
                contentStream.showText("Анкета пользователя");
                contentStream.endText();

                contentStream.setFont(font, 12);
                contentStream.beginText();
                contentStream.newLineAtOffset(50, 720);
                contentStream.showText("ID: " + user.getId());
                contentStream.newLineAtOffset(0, -20);
                contentStream.showText("Имя: " + user.getUsername());
                contentStream.newLineAtOffset(0, -20);
                contentStream.showText("Email: " + user.getEmail());
                contentStream.endText();
            }

            // конвертация в байты
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            document.save(baos);
            return baos.toByteArray();
        } catch (IOException e) {
            log.error("Ошибка при генерации PDF для пользователя с ID: {}", user.getId(), e);
            throw e;
        }
    }
}
