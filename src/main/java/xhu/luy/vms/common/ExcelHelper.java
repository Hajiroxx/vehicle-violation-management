package xhu.luy.vms.common;

import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/** Excel 读写工具（Apache POI）。只处理第一个工作表，第一行约定为表头。 */
public final class ExcelHelper {

    private static final String[] DATE_PATTERNS = {"yyyy-MM-dd", "yyyy/M/d", "yyyy.MM.dd", "yyyyMMdd", "yyyy年M月d日"};

    private ExcelHelper() {
    }

    /** 读取第一个工作表，跳过表头；每个单元格转成去掉首尾空白的字符串，整行为空的行会被忽略。 */
    public static List<List<String>> read(InputStream in) throws IOException {
        try (Workbook wb = WorkbookFactory.create(in)) {
            Sheet sheet = wb.getSheetAt(0);
            Row head = sheet.getRow(0);
            int cols = head == null ? 0 : head.getLastCellNum();
            DataFormatter fmt = new DataFormatter();
            List<List<String>> rows = new ArrayList<>();
            for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) {
                    continue;
                }
                List<String> cells = new ArrayList<>();
                boolean blank = true;
                for (int c = 0; c < cols; c++) {
                    String value = format(row.getCell(c), fmt);
                    if (!value.isEmpty()) {
                        blank = false;
                    }
                    cells.add(value);
                }
                if (!blank) {
                    rows.add(cells);
                }
            }
            return rows;
        }
    }

    private static String format(Cell cell, DataFormatter fmt) {
        if (cell == null) {
            return "";
        }
        if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
            return cell.getLocalDateTimeCellValue().toLocalDate().toString();
        }
        return fmt.formatCellValue(cell).trim();
    }

    public static String toDoubleString(Double value) {
        return value == null ? "" : (value == Math.rint(value) ? String.valueOf(value.longValue()) : String.valueOf(value));
    }

    public static Double toDouble(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        try {
            return Double.valueOf(text.replace(",", "").replace("元", "").trim());
        } catch (NumberFormatException e) {
            throw new BusinessException("无法识别的数字：" + text);
        }
    }

    public static Integer toInteger(String text) {
        Double value = toDouble(text);
        return value == null ? null : (int) Math.round(value);
    }

    public static LocalDate toDate(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        for (String pattern : DATE_PATTERNS) {
            try {
                return LocalDate.parse(text.trim(), DateTimeFormatter.ofPattern(pattern));
            } catch (DateTimeParseException ignored) {
                // 尝试下一种格式
            }
        }
        throw new BusinessException("无法识别的日期：" + text);
    }

    /** 简单的 xlsx 写入器。 */
    public static final class Writer implements Closeable {

        private final XSSFWorkbook workbook = new XSSFWorkbook();
        private final Sheet sheet = workbook.createSheet("Sheet1");
        private int rowIdx = 0;

        public Writer header(String... names) {
            row(names);
            return this;
        }

        public Writer row(Object... values) {
            Row row = sheet.createRow(rowIdx++);
            for (int i = 0; i < values.length; i++) {
                Cell cell = row.createCell(i);
                Object value = values[i];
                if (value instanceof Number number) {
                    cell.setCellValue(number.doubleValue());
                } else if (value instanceof LocalDate date) {
                    cell.setCellValue(date.toString());
                } else if (value != null) {
                    cell.setCellValue(value.toString());
                }
            }
            return this;
        }

        public void write(OutputStream out) throws IOException {
            workbook.write(out);
        }

        @Override
        public void close() throws IOException {
            workbook.close();
        }
    }
}
