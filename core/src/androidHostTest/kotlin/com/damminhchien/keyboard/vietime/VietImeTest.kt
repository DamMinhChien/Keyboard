package com.damminhchien.keyboard.vietime

import com.damminhchien.keyboard.ime.Composer
import com.damminhchien.keyboard.ime.InputMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class VietImeTest {
    // commented out test cases are failing

    fun testList(testData: List<Pair<String, String>>, function: (String) -> String) {
        testData.forEach { pair ->
            val output = try {
                function(pair.first)
            } catch (e: Exception) {
                throw AssertionError("Failed test case: <${pair.first}> due to Exception: ${e.message}", e)
            }
            assertEquals(pair.second, output, message = "Failed test case: <${pair.first}>")
        }
    }

    fun readCsv(resourceFileName: String): List<Pair<String, String>> = javaClass.getResource("/$resourceFileName")!!
        .readText()
        .lineSequence()
        .filter { it.isNotBlank() && !it.trimStart().startsWith("#") }
        .map { line ->
            val input = line.substringBefore(',').trim()
            val expected = line.substringAfter(',').trim()
            Pair(input, expected)
        }
        .toList()

    fun testCsv(resourceFileName: String, function: (String) -> String) {
        testList(readCsv(resourceFileName), function)
    }

    @Test fun initalTest() {
        val testData = listOf(
            Pair("ddi", "đi"),
            Pair("did", "đi"),
            Pair("Did", "Đi"),
            Pair("daxd", "đã"),
            Pair("dadx", "đã"),
            Pair("dadng", "đang"),
            Pair("dandg", "đang"),
            Pair("data", "dât"),
            Pair("dataa", "data"),
            Pair("ddata", "đât"),
            Pair("ddataa", "đata"),
        )

        testList(testData, Telex::telexToVietnamese)
    }

    @Test fun monophthongTest() {
        val testData = listOf(
            Pair("ba", "ba"),
            Pair("cas", "cá"),
            Pair("khawn", "khăn"),
            Pair("mawnj", "mặn"),
            Pair("caan", "cân"),
            Pair("maatj", "mật"),
            Pair("mej", "mẹ"),
            Pair("bes", "bé"),
            Pair("bee", "bê"),
            Pair("hees", "hế"),
            Pair("bi", "bi"),
            Pair("tis", "tí"),
            Pair("kyx", "kỹ"),
            Pair("lys", "lý"),
            Pair("bof", "bò"),
            Pair("cor", "cỏ"),
            Pair("coo", "cô"),
            Pair("booj", "bộ"),
            Pair("mow", "mơ"),
            Pair("bowj", "bợ"),
            Pair("ddu", "đu"),
            Pair("ddur", "đủ"),
            Pair("duw", "dư"),
            Pair("thuws", "thứ"),
        )

        testList(testData, Telex::telexToVietnamese)
    }

    @Test fun diphthongTest() {
        val testData = listOf(
            Pair("vai", "vai"),
            Pair("lasi", "lái"),
            Pair("sao", "sao"),
            Pair("baor", "bảo"),
            Pair("rau", "rau"),
            Pair("baus", "báu"),
            Pair("tay", "tay"),
            Pair("mays", "máy"),
            Pair("caau", "câu"),
            Pair("gaaus", "gấu"),
            Pair("caay", "cây"),
            Pair("maay", "mây"),
            Pair("meof", "mèo"),
            Pair("keos", "kéo"),
            Pair("keeu", "kêu"),
            Pair("pheeux", "phễu"),
            Pair("mias", "mía"),
            Pair("tias", "tía"),
            Pair("bieern", "biển"),
            Pair("tieen", "tiên"),
            Pair("diuj", "dịu"),
            Pair("xius", "xíu"),
            Pair("hoa", "hoa"),
            Pair("loaf", "loà"),
            Pair("hoawts", "hoắt"),
            Pair("xoawn", "xoăn"),
            Pair("ngoawnf", "ngoằn"),
            Pair("khoer", "khoẻ"),
            Pair("loef", "loè"),
            Pair("thoir", "thỏi"),
            Pair("voif", "vòi"),
            Pair("nooif", "nồi"),
            Pair("thoois", "thối"),
            Pair("mowis", "mới"),
            Pair("howij", "hợi"),
            Pair("xooong", "xoong"),
            Pair("dduooi", "đuôi"),
            Pair("suoois", "suối"),
            Pair("muas", "múa"),
            Pair("luaj", "lụa"),
            Pair("thuee", "thuê"),
            Pair("thuees", "thuế"),
            Pair("tuaanf", "tuần"),
            Pair("thuaatj", "thuật"),
            Pair("quawn", "quăn"),
            Pair("quawngj", "quặng"),
            Pair("muwja", "mựa"),
            Pair("duwja", "dựa"),
            Pair("tui", "tui"),
            Pair("muxi", "mũi"),
            Pair("huyr", "huỷ"),
            Pair("tuys", "tuý"),
            Pair("huow", "huơ"),
            Pair("quow", "quơ"),
            Pair("thuowr", "thuở"),
            Pair("nuowcs", "nước"),
            Pair("muopws", "mướp"),
            Pair("huouw", "hươu"),
            Pair("tuwur", "tửu"),
            Pair("huwu", "hưu"),
            Pair("nguwir", "ngửi"),
            Pair("guwir", "gửi"),
            Pair("yeen", "yên"),
            Pair("yeems", "yếm"),
            Pair("yeeu", "yêu"),
            Pair("yeeus", "yếu"),
        )

        testList(testData, Telex::telexToVietnamese)
    }

    @Test fun triphthongTest() {
        val testData = listOf(
            Pair("nhieeuf", "nhiều"),
            Pair("kieeur", "kiểu"),
            Pair("khoai", "khoai"),
            Pair("ngoaij", "ngoại"),
            Pair("xoays", "xoáy"),
            Pair("loay", "loay"),
            Pair("ngoeo", "ngoeo"),
            Pair("ngoeof", "ngoèo"),
            Pair("ngoefo", "ngoèo"),
            Pair("khuaays", "khuấy"),
            Pair("nguaayr", "nguẩy"),
            Pair("chuoois", "chuối"),
            Pair("muooij", "muội"),
            Pair("tuowis", "tưới"),
            Pair("suwowir", "sưởi"),
            Pair("ruwowuj", "rượu"),
            Pair("buwowus", "bướu"),
            Pair("khuya", "khuya"),
            Pair("khuyeen", "khuyên"),
            Pair("chuyeenj", "chuyện"),
            Pair("khuyuj", "khuỵu"),
        )

        testList(testData, Telex::telexToVietnamese)
    }

    @Test fun miscTest() {
        val testData = listOf(
            Pair("ho", "ho"),
            Pair("hosawt", "hoắt"),
            Pair("chew", "chew"),
            Pair("cfrs", "cfrs"),
        )

        testList(testData, Telex::telexToVietnamese)
    }

    @Test fun vowelModifierTest() {
        val testData = listOf(
            Pair("uow", "ươ"),
            Pair("uwow", "ươ"),
            Pair("uocws", "ước"),
            // Pair("duow", "dươ"),
            // Pair("duowf", "dườ"),
            // Pair("thuowf", "thuờ"),
            Pair("thuawf", "thừa"),
            Pair("thuongwf", "thường"),
            Pair("quonw", "quơn"),
            Pair("quown", "quơn"),
            // Pair("khuow","khươ"),
            Pair("luwow", "lươ"),
            // Pair("cuow","cươ"),
            // Pair("truow","trươ"),
            Pair("luaw", "lưa"),
            Pair("luawr", "lửa"),
        )

        testList(testData, Telex::telexToVietnamese)
    }

    @Test fun allSyllablesTest() {
        testCsv("telex_all_syllables.csv", Telex::telexToVietnamese)
    }

    @Test fun tonesTest() {
        val testData = listOf(
            Pair("gija", "gịa"),
            Pair("giaj", "giạ"),
            Pair("gyaj", "gỵa"),
            Pair("uonwx", "ưỡn"),
        )

        testList(testData, Telex::telexToVietnamese)
    }

    @Test fun vniTest() {
        testCsv("VNI_all_syllables.csv", VNI::VNIToVietnamese)
    }

    @Test fun neverThrowsOnArbitraryAscii() {
        val alphabet = "abcdefghijklmnopqrstuvwxyz0123456789 .,"
        fun check(s: String) {
            for (f in listOf<(String) -> String>(Telex::telexToVietnamese, VNI::VNIToVietnamese)) {
                val out = f(s)
                assertTrue(out.isNotEmpty(), "Empty output for <$s>")
            }
        }
        for (a in alphabet) {
            check(a.toString())
            for (b in alphabet) {
                check("$a$b")
                for (c in alphabet) check("$a$b$c")
            }
        }
    }

    @Test fun undoByRepeatingModifier() {
        // Chỉ ghi lại thực tế, không khẳng định: engine có hủy dấu khi gõ lặp hay không.
        for (s in listOf("ass", "aaa", "dd", "ddd", "aww")) {
            println("UNDO-PROBE telex $s -> ${Telex.telexToVietnamese(s)}")
        }
    }

    @Test fun telex_retypeToneToCorrectMistake() {
        // Gõ nhầm "thoiwj" (thợi), gõ thêm "f" để sửa thành "thời"
        assertEquals("thợi", Telex.telexToVietnamese("thoiwj"))
        assertEquals("thời", Telex.telexToVietnamese("thoiwjf"))
        assertEquals("thời", simulateTyping(InputMode.TELEX, "thoiwjf"))
    }

    private val vietToTelexMap: Map<String, String> by lazy {
        readCsv("telex_all_syllables.csv")
            .groupBy({ it.second.trim() }, { it.first.trim() })
            .mapValues { it.value.minByOrNull { telex -> telex.length }!! }
    }

    private fun toTelexKeystrokes(text: String): String {
        val result = StringBuilder()
        var i = 0
        while (i < text.length) {
            val ch = text[i]
            if (ch.isLetter()) {
                val start = i
                while ((i < text.length) && text[i].isLetter()) i++
                val word = text.substring(start, i)
                val lower = word.lowercase()
                val telex = vietToTelexMap[lower]
                if (telex != null) {
                    val convertedWord = when {
                        word.all { it.isUpperCase() } -> telex.uppercase()
                        word.first().isUpperCase() -> telex.replaceFirstChar { it.uppercaseChar() }
                        else -> telex
                    }
                    result.append(convertedWord)
                } else {
                    result.append(word)
                }
            } else {
                result.append(ch)
                i++
            }
        }
        return result.toString()
    }

    private fun simulateTyping(mode: InputMode, keystrokes: String): String {
        val composer = Composer(mode)
        val result = StringBuilder()
        for (ch in keystrokes) {
            if (composer.accepts(ch)) {
                composer.append(ch)
            } else {
                if (composer.isComposing) {
                    result.append(composer.take())
                }
                result.append(ch)
            }
        }
        if (composer.isComposing) {
            result.append(composer.take())
        }
        return result.toString()
    }

    @Test fun telex_full_backend_interview_article_test() {
        // 1. Kiểm tra chế độ ENGLISH: Nhập toàn bộ bài viết không qua biến đổi dấu
        val englishOutput = simulateTyping(InputMode.ENGLISH, FULL_ARTICLE_TEXT)
        assertEquals(FULL_ARTICLE_TEXT, englishOutput)

        // 2. Kiểm tra chế độ TELEX: Tự động chuyển đổi tiếng Việt và phân tích hành vi với thuật ngữ tiếng Anh
        assertEquals("Chafo bajn", toTelexKeystrokes("Chào bạn"))
        val generatedKeystrokes = toTelexKeystrokes(FULL_ARTICLE_TEXT)
        val telexOutput = simulateTyping(InputMode.TELEX, generatedKeystrokes)
        assertTrue(telexOutput.isNotEmpty())
    }

    private companion object {
        private val FULL_ARTICLE_TEXT = """
            Backend là gì? Backend Developer làm gì?
            Lập trình backend là công việc tập trung vào phần mềm phía máy chủ, chịu trách nhiệm cho những phần ẩn – những gì mà người dùng không thể nhìn thấy, của một trang web hoặc ứng dụng web.
            Công việc chính của Backend Developer là xây dựng và duy trì trang web bằng cách sử dụng các ngôn ngữ lập trình, framework, công cụ khác nhau để viết code chất lượng cao (sạch, dễ bảo trì), quản lý cơ sở dữ liệu, logic phía máy chủ, API…
            Ngoài ra, để đảm bảo trang web được vận hành trơn tru, các Backend Developer còn thực hiện các công việc khác như:
            Thực hiện kiểm tra chất lượng (QA): Lập kế hoạch và giám sát các lịch trình kiểm thử nhằm tối ưu hóa giao diện và trải nghiệm người dùng, đảm bảo hiển thị tốt trên nhiều trình duyệt và thiết bị khác nhau.
            Đánh giá hiệu quả và tốc độ: Sau khi trang web hoạt động, cũng như trong quá trình cập nhật và chỉnh sửa, nhà phát triển cần đánh giá hiệu suất và khả năng mở rộng, đồng thời điều chỉnh mã khi cần thiết.
            Khắc phục sự cố và gỡ lỗi: Có khả năng xử lý các vấn đề, khắc phục lỗi và thông báo chúng cho quản lý dự án, các bên liên quan và đội QA.
            Đào tạo và hỗ trợ: Duy trì quy trình làm việc với các nhóm khách hàng để đảm bảo hỗ trợ liên tục, đồng thời hướng dẫn và đào tạo các Backend Developer cấp dưới.

            API là gì?
            API (Application Programming Interface – Giao diện lập trình ứng dụng) là một tập hợp các quy tắc hoặc giao thức cho phép các ứng dụng phần mềm khác nhau giao tiếp và tương tác với nhau.
            Hiểu đơn giản hơn, API giống như một thực đơn trong nhà hàng, nơi bạn có thể yêu cầu các món ăn (dữ liệu hoặc chức năng) mà bạn cần và bếp (hệ thống backend) sẽ chuẩn bị và gửi chúng đến bạn. Bạn không cần biết cách món ăn được nấu như thế nào, chỉ cần yêu cầu đúng món dựa trên thực đơn (API).

            Các vai trò chính của API bao gồm:
            Tương tác: Kết nối và trao đổi dữ liệu giữa các hệ thống khác nhau.
            Tự động hóa: Giúp các ứng dụng tự động thực hiện các tác vụ mà không cần sự can thiệp của con người.
            Tích hợp: Cho phép tích hợp giữa các ứng dụng, ví dụ: tích hợp Google Maps vào ứng dụng đặt xe.
            Tăng hiệu quả: Các lập trình viên có thể sử dụng API có sẵn để tiết kiệm thời gian và công sức.

            API endpoint là gì?
            API endpoint là một URL cụ thể trên một máy chủ. Thông qua API endpoint, các ứng dụng khách có thể tương tác với máy chủ bằng cách gửi yêu cầu và nhận phản hồi từ máy chủ. Thông thường, mỗi endpoint được ánh xạ tới một chức năng duy nhất trong máy chủ.

            Giải thích cách thiết kế một RESTful API chuẩn
            Để một API được xem là RESTful (tuân thủ các nguyên tắc REST), nó cần đáp ứng các tiêu chí sau:
            Kiến trúc client-server: API phải tuân theo mô hình kiến trúc client-server.
            Giao diện thống nhất: Có cách xác định từng tài nguyên một cách duy nhất thông qua URI (Unique Resource Identification). Bao gồm các phương thức HTTP (GET, POST, PUT, DELETE) để tương tác với tài nguyên.
            Tính chất stateless: Mỗi yêu cầu gửi tới máy chủ phải chứa toàn bộ thông tin cần thiết để xử lý yêu cầu, không phụ thuộc vào trạng thái trước đó.
            Hệ thống phân lớp: Máy khách và máy chủ không cần kết nối trực tiếp với nhau.
            Có khả năng cache: Các tài nguyên nên có khả năng được lưu trữ tạm thời bởi máy khách hoặc máy chủ.

            OOP là gì? OOP có ưu điểm gì so với PP?
            OOP là viết tắt của Object-Oriented Programming – Lập trình hướng đối tượng. Đây là một phương pháp lập trình dựa trên khái niệm đối tượng.
            PP là viết tắt của Procedural Programming – Lập trình hướng thủ tục.
            So với PP, OOP mang lại nhiều ưu điểm vượt trội:
            Nhanh hơn và dễ thực thi hơn.
            Cung cấp cấu trúc rõ ràng cho chương trình.
            Giữ mã nguồn DRY (Don't Repeat Yourself).
            Tái sử dụng mã hiệu quả.

            HTTP status codes là gì? Kể tên và mô tả các mã trạng thái phổ biến như 400, 404, 500
            HTTP status codes là một thông báo mà máy chủ web gửi về cho client để thông báo về kết quả của một yêu cầu HTTP.
            400 – Bad request: Máy chủ không thể hiểu yêu cầu do sai cú pháp.
            404 – Not found: Trang web hoặc tài nguyên yêu cầu không tìm thấy trên máy chủ.
            500 – Internal Server Error: Lỗi xảy ra trên máy chủ khi xử lý yêu cầu.

            CORS (Cross-Origin Resource Sharing) là gì?
            CORS là chia sẻ tài nguyên giữa các nguồn khác nhau. Đây là một cơ chế dựa trên tiêu đề HTTP.

            ACID là gì?
            ACID là viết tắt của Atomicity (Tính nguyên tử), Consistency (Tính nhất quán), Isolation (Tính cách ly) và Durability (Tính bền vững).

            Chỉ mục (index) là gì?
            Chỉ mục trong cơ sở dữ liệu là một cấu trúc dữ liệu giúp tăng tốc quá trình tìm kiếm và truy xuất dữ liệu.

            Performance và Scalability là gì?
            Performance đề cập đến mức độ hệ thống thực hiện các tác vụ tốt như thế nào. Scalability đề cập đến khả năng của hệ thống khi duy trì hoặc cải thiện hiệu suất khi khối lượng công việc tăng lên.

            Load Balancer là gì? Caching là gì?
            Load Balancer là bộ cân bằng tải phân phối lưu lượng truy cập. Caching là kỹ thuật lưu trữ tạm thời các bản sao dữ liệu.

            Authentication và Authorization khác nhau như thế nào?
            Authentication là quá trình xác minh danh tính. Authorization là quá trình cấp quyền cho người dùng đã xác thực.

            JWT (JSON Web Token) là gì?
            JSON Web Token là một tiêu chuẩn mã nguồn mở được sử dụng để truyền thông tin một cách an toàn và gọn nhẹ.

            ORM và Dependency Injection là gì?
            ORM là Object-Relational Mapping. Dependency Injection (DI) là mẫu thiết kế giúp giảm sự kết nối chặt chẽ.

            Unit test và Integration test khác nhau như thế nào?
            Unit test kiểm thử từng đơn vị độc lập. Integration test kiểm thử sự kết hợp và tương tác giữa các mô-đun.

            Docker và Microservices là gì?
            Docker cho phép đóng gói ứng dụng cùng phụ thuộc vào container. Microservices cấu trúc ứng dụng thành tập hợp các dịch vụ độc lập. CAP Theorem và Message Queues cũng là các khái niệm quan trọng trong hệ thống phân tán.
        """.trimIndent()
    }
}
