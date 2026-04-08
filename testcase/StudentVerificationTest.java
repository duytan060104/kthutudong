package testcase;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.annotations.*;
import pages.LoginPage;
import pages.StudentPage;
import java.io.FileReader;
import java.time.Duration;
import org.openqa.selenium.chrome.ChromeOptions;

// --- Thư viện Apache POI để làm việc với Excel ---
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.io.FileOutputStream;
import java.io.File;

public class StudentVerificationTest {
    WebDriver driver;
    LoginPage loginPage;
    StudentPage studentPage;

    // Các biến dùng cho Báo cáo Excel
    Workbook workbook;
    Sheet sheet;
    int rowIndex = 1;

    @BeforeClass
    public void setup() throws Exception {
        System.out.println("KHỞI TẠO TRÌNH DUYỆT & ĐĂNG NHẬP");
        System.out.println("========================================================");
        
        // --- BẮT ĐẦU: KHỞI TẠO FILE EXCEL ---
        workbook = new XSSFWorkbook();
        sheet = workbook.createSheet("Kết quả xác minh");
        
        // Tạo dòng tiêu đề (Header)
        Row headerRow = sheet.createRow(0);
        String[] columns = {"Mã (Dự kiến)", "Mã (Thực tế)", "Tên (Dự kiến)", "Tên (Thực tế)", 
                            "SĐT (Dự kiến)", "SĐT (Thực tế)", "Email (Dự kiến)", "Email (Thực tế)", "Kết quả", "Ghi chú"};
        for (int i = 0; i < columns.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(columns[i]);
            
            // In đậm tiêu đề
            CellStyle style = workbook.createCellStyle();
            Font font = workbook.createFont();
            font.setBold(true);
            style.setFont(font);
            cell.setCellStyle(style);
        }
        // --- KẾT THÚC: KHỞI TẠO FILE EXCEL ---

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--lang=vi-VN");

        driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));

        loginPage = new LoginPage(driver);
        studentPage = new StudentPage(driver);

        driver.get("https://elearning.plt.pro.vn/");
        loginPage.login("test.pltsolutions@gmail.com", "plt@intern_051224");
        studentPage.goToMenu();
    }

    @DataProvider(name = "studentData")
    public Object[][] getStudentData() throws Exception {
        JSONParser parser = new JSONParser();
        JSONObject root = (JSONObject) parser.parse(new FileReader("src/student_data.json"));
        JSONArray studentList = (JSONArray) root.get("studentList");

        Object[][] data = new Object[studentList.size()][4];
        for (int i = 0; i < studentList.size(); i++) {
            JSONObject student = (JSONObject) studentList.get(i);
            data[i][0] = student.get("expectedName");
            data[i][1] = student.get("expectedPhone");
            data[i][2] = student.get("expectedAddress");
            data[i][3] = student.get("expectedDob");
        }
        return data;
    }

    @Test(dataProvider = "studentData", description = "Xác minh chi tiết học viên")
    public void testAddAndVerify(String expectedName, String expectedPhone, String expectedAddress, String expectedDob) throws InterruptedException {
        String timeStamp = String.valueOf(System.currentTimeMillis()).substring(8);
        String uniqueCode = "VER" + timeStamp;
        String expectedEmail = "v" + timeStamp + "@plt.vn";

        System.out.println("\n[MỤC TIÊU] " + expectedName + " (Mã: " + uniqueCode + ")");
        System.out.println("   -> Đang nhập liệu vào Form...");
        
        studentPage.clickAddNewButton();
        studentPage.fillStudentForm(
            expectedName, uniqueCode, expectedEmail,
            expectedPhone, expectedAddress, expectedDob, "Nam"
        );
        studentPage.clickSaveForm();
        studentPage.clickOK();

        System.out.println("   -> Đang tìm kiếm lại để đối chiếu...");
        studentPage.searchStudent(uniqueCode);

        String actualCode = studentPage.getStudentCodeText();
        String actualFullName = studentPage.getStudentFullNameText();
        String actualPhone = studentPage.getStudentPhoneText();
        String actualEmail = studentPage.getStudentEmailText();

        // --- BẮT ĐẦU: LOGIC GHI DỮ LIỆU SO SÁNH VÀO EXCEL ---
        String status = "PASS";
        StringBuilder note = new StringBuilder();

        if (!actualCode.equals(uniqueCode)) { status = "FAIL"; note.append("Sai Mã; "); }
        if (!actualFullName.trim().equals(expectedName)) { status = "FAIL"; note.append("Sai Tên; "); }
        if (!actualPhone.trim().equals(expectedPhone)) { status = "FAIL"; note.append("Sai SĐT; "); }
        if (!actualEmail.trim().equals(expectedEmail)) { status = "FAIL"; note.append("Sai Email; "); }

        Row row = sheet.createRow(rowIndex++);
        row.createCell(0).setCellValue(uniqueCode);
        row.createCell(1).setCellValue(actualCode);
        row.createCell(2).setCellValue(expectedName);
        row.createCell(3).setCellValue(actualFullName.trim());
        row.createCell(4).setCellValue(expectedPhone);
        row.createCell(5).setCellValue(actualPhone.trim());
        row.createCell(6).setCellValue(expectedEmail);
        row.createCell(7).setCellValue(actualEmail.trim());
        row.createCell(8).setCellValue(status);
        row.createCell(9).setCellValue(note.toString().isEmpty() ? "Trùng khớp" : note.toString());
        // --- KẾT THÚC: LOGIC GHI EXCEL ---

        // TestNG Assert (để ghi nhận trạng thái lên console và báo cáo của TestNG)
        Assert.assertEquals(actualCode, uniqueCode, "Lỗi: Mã học viên không khớp!");
        Assert.assertEquals(actualFullName.trim(), expectedName, "Lỗi: Tên không khớp!");
        Assert.assertEquals(actualPhone.trim(), expectedPhone, "Lỗi: Số điện thoại không khớp!");
        Assert.assertEquals(actualEmail.trim(), expectedEmail, "Lỗi: Email không khớp!");
        
        System.out.println("   => [PASSED] Tất cả dữ liệu hiển thị trên bảng khớp 100% với đầu vào.");
    }
    
    // Hàm này tự động chạy sau MỖI học viên, giúp đóng mọi popup bị kẹt nếu test trước đó fail
    @AfterMethod
    public void resetState() {
        driver.navigate().refresh();
        try { Thread.sleep(3000); } catch (Exception e) {}
    }

    @AfterClass
    public void tearDown() { 
        System.out.println("\n========================================================");
        System.out.println("KẾT THÚC XÁC MINH CHI TIẾT VÀ XUẤT BÁO CÁO");
        
        // --- BẮT ĐẦU: LƯU FILE EXCEL RA Ổ ĐĨA ---
        try {
            // Tự động căn chỉnh độ rộng cột cho đẹp
            for (int i = 0; i < 10; i++) {
                sheet.autoSizeColumn(i);
            }
            // Xuất file ra thư mục của project
            String filePath = System.getProperty("user.dir") + File.separator + "BaoCao_XacMinh_HocVien.xlsx";
            FileOutputStream out = new FileOutputStream(new File(filePath));
            workbook.write(out);
            out.close();
            workbook.close();
            System.out.println("[INFO] Đã xuất báo cáo Excel thành công tại: " + filePath);
        } catch (Exception e) {
            System.out.println("[WARNING] Lỗi khi xuất file Excel: " + e.getMessage());
        }
        // --- KẾT THÚC: LƯU FILE EXCEL ---

        if(driver != null) driver.quit(); 
    }
}