package com.damminhchien.keyboard.emoji

/**
 * Tên và từ khóa tiếng Việt của từng emoji trong [EmojiData], phục vụ tìm kiếm ngoại tuyến.
 * Mỗi dòng: emoji, dấu cách, rồi các cụm cách nhau bằng dấu chấm phẩy; cụm đầu là tên chính.
 */
object EmojiKeywords {
    /** [words]: mỗi cụm từ khóa đã bỏ dấu và tách sẵn thành các từ, cụm đầu là tên chính. */
    private class Entry(val name: String, val words: List<List<String>>)

    private val entries: Map<String, Entry> by lazy {
        EMOJI_KEYWORD_DATA.lines().mapNotNull(::parseLine).toMap()
    }

    private fun parseLine(line: String): Pair<String, Entry>? {
        val trimmed = line.trim()
        val cut = trimmed.indexOf(' ')
        val rest = if (cut > 0) trimmed.substring(cut + 1) else ""
        val phrases = rest.split(';').map { it.trim() }.filter { it.isNotEmpty() }
        return phrases.firstOrNull()?.let { name ->
            key(trimmed.substring(0, cut)) to Entry(name, phrases.map { foldVietnamese(it).split(' ') })
        }
    }

    private fun key(emoji: String) = emoji.replace("️", "")

    /** Tên chính (có dấu) của [emoji], null nếu chưa có dữ liệu. */
    fun nameOf(emoji: String): String? = entries[key(emoji)]?.name

    /** Các cụm từ khóa đã bỏ dấu và tách từ, cụm đầu là tên chính. */
    internal fun foldedPhrases(emoji: String): List<List<String>>? = entries[key(emoji)]?.words
}

private const val EMOJI_KEYWORD_DATA = """
😀 mặt cười; cười; vui; hớn hở
😃 cười tươi; cười to; vui; mở miệng
😄 cười mắt cười; vui vẻ; hạnh phúc
😁 cười toe; nhe răng; cười hở răng
😆 cười híp mắt; cười lớn; haha
😅 cười đổ mồ hôi; cười gượng; hú hồn
🤣 cười lăn; cười ngặt nghẽo; lol; buồn cười
😂 cười ra nước mắt; cười chảy nước mắt; lol; buồn cười
🙂 cười nhẹ; mỉm cười
🙃 mặt lộn ngược; cười ngược; mỉa mai; đùa
😉 nháy mắt; đưa mắt; tinh nghịch
😊 cười ửng hồng; hạnh phúc; đỏ mặt; dễ thương
😇 thiên thần; hiền; vầng hào quang; ngoan
🥰 yêu; tim xung quanh; được yêu; thương
😍 mắt trái tim; mê; yêu; thích
🤩 mắt sao; choáng ngợp; wow; ngưỡng mộ
😘 hôn gió; thơm; hôn; thả tim
😗 hôn; chu môi
😚 hôn nhắm mắt; hôn; thơm
😋 ngon; thèm; liếm môi; đồ ăn
😛 lè lưỡi; thè lưỡi; chọc
😜 nháy mắt lè lưỡi; tinh nghịch; đùa
🤪 điên; khùng; ngố; quậy
😝 lè lưỡi nhắm mắt; chọc; trêu
🤑 mê tiền; tiền; giàu; đô la
🤗 ôm; ôm chặt; dang tay
🤭 che miệng; cười thầm; hí hí; ồ
🤫 suỵt; im lặng; bí mật
🤔 suy nghĩ; nghĩ; ừm; băn khoăn
🤐 kéo khóa miệng; im; câm; giữ bí mật
🤨 nhướng mày; nghi ngờ; hoài nghi
😐 mặt trơ; vô cảm; bình thường
😑 không biểu cảm; chán; vô cảm
😶 không miệng; câm lặng; im
😏 cười nhếch mép; tự mãn; gian
😒 chán; không vui; khó chịu; liếc
🙄 đảo mắt; trợn mắt; chán; bó tay
😬 nhăn nhó; ngượng; nhe răng; xấu hổ
😌 nhẹ nhõm; thanh thản; yên tâm
😔 buồn; trầm ngâm; thất vọng
😪 buồn ngủ; mệt; bong bóng mũi
😴 ngủ; ngủ say; zzz; buồn ngủ
😷 khẩu trang; ốm; bệnh; đeo khẩu trang
🤒 sốt; ốm; nhiệt kế; bệnh
🤕 băng đầu; đau; bị thương; bệnh
🤢 buồn nôn; ghê; xanh mặt; ói
🤮 nôn; ói; ghê tởm
🤧 hắt hơi; cảm; sổ mũi; khăn giấy
🥵 nóng; nóng bức; đỏ mặt; mồ hôi
🥶 lạnh; cóng; đóng băng; rét
🥴 chóng mặt; say; choáng; lảo đảo
😵 hoa mắt; choáng; ngất; xỉu
🤯 nổ đầu; sốc; choáng váng; bùng nổ
🤠 cao bồi; mũ cao bồi
🥳 ăn mừng; tiệc; sinh nhật; mũ tiệc
😎 ngầu; kính râm; kính mát; cool
🤓 mọt sách; mọt; kính cận; thông minh
🧐 kính một mắt; soi; xem xét; tò mò
😕 bối rối; khó hiểu; lúng túng
😟 lo lắng; lo; bất an
🙁 buồn nhẹ; hơi buồn; mếu
😮 ngạc nhiên; há miệng; wow; ồ
😲 sửng sốt; kinh ngạc; sốc
😳 đỏ mặt; ngượng; ngại; xấu hổ; bối rối
🥺 van xin; năn nỉ; mắt cún; thương
😦 cau mày há miệng; lo sợ; sốc
😨 sợ hãi; sợ; hoảng
😰 lo lắng đổ mồ hôi; lo sợ; hoảng
😢 khóc; rơi nước mắt; buồn
😭 khóc to; khóc nức nở; khóc lóc; buồn
😱 hét; sợ hãi; kinh hoàng; hoảng loạn
😖 bực bội; khổ sở; nhăn nhó
😞 thất vọng; buồn; chán nản
😓 mồ hôi lạnh; vất vả; buồn
😩 mệt mỏi; chán nản; than thở
😤 tức giận; hừ; phì phò; bực
😡 giận dữ; tức; mặt đỏ; nổi giận
😠 giận; tức giận; bực
🤬 chửi thề; chửi; tức điên
😈 quỷ; ác quỷ; sừng; tinh quái
👋 vẫy tay; chào; tạm biệt; xin chào
🤚 giơ tay; bàn tay giơ lên; dừng
✋ giơ tay; dừng; bàn tay; stop; high five
🖖 chào vulcan; vulcan; kiểu spock
👌 ok; được; tuyệt
🤏 chút xíu; nhỏ; bóp ngón tay; ít
✌️ chữ v; hòa bình; chiến thắng; kéo; yeah
🤞 bắt chéo ngón tay; cầu may; may mắn
🤟 yêu bạn; i love you; rock
🤘 rock; cúi chào rock; sừng
🤙 gọi điện; gọi tôi; shaka; thư giãn
👈 chỉ trái; trái; chỉ sang trái
👉 chỉ phải; phải; chỉ sang phải
👆 chỉ lên; trên; ngón trỏ lên
👇 chỉ xuống; dưới; ngón trỏ xuống
☝️ ngón trỏ lên; một; chỉ lên
👍 thích; like; tốt; đồng ý; ngón cái lên
👎 không thích; dislike; xấu; ngón cái xuống
✊ nắm đấm; đoàn kết; sức mạnh
👊 đấm; nắm đấm; đập tay
🤛 nắm đấm trái; chạm nắm đấm
🤜 nắm đấm phải; chạm nắm đấm
👏 vỗ tay; hoan hô; tán thưởng
🙌 giơ hai tay; hoan hô; ăn mừng; yeah
👐 mở hai tay; xòe tay; ôm
🤲 hai tay hứng; cầu nguyện; xin
🤝 bắt tay; thỏa thuận; hợp tác
🙏 cảm ơn; chắp tay; cầu nguyện; xin; làm ơn
✍️ viết; bàn tay viết; ký
💅 sơn móng tay; làm móng; điệu
🤳 tự sướng; selfie; chụp ảnh
💪 cơ bắp; khỏe; mạnh; gồng
🦵 chân; đùi
🦶 bàn chân; chân
👂 tai; nghe
👃 mũi; ngửi
🧠 não; bộ não; thông minh
🦷 răng
👀 mắt; nhìn; xem; hóng
👅 lưỡi; liếm
👄 miệng; môi; hôn
👶 em bé; trẻ sơ sinh; bé
🧒 trẻ em; đứa trẻ
👦 bé trai; con trai; cậu bé
👧 bé gái; con gái; cô bé
🧑 người; người lớn
👨 đàn ông; nam; ông; anh
👩 phụ nữ; nữ; bà; chị
🧓 người già; cụ
👴 ông già; ông; cụ ông
👵 bà già; bà; cụ bà
🙍 cau mày; buồn; người cau có
🙎 bĩu môi; hờn dỗi; dỗi
🙅 không được; cấm; chéo tay; không
🙆 được; ok; tay trên đầu
💁 lễ tân; hướng dẫn; hất tóc; đưa tay
🙋 giơ tay; xung phong; tôi; phát biểu
🙇 cúi chào; xin lỗi; cúi đầu; cảm ơn
🤦 ôm mặt; che mặt; bó tay; chán
🤷 nhún vai; không biết; kệ
👮 cảnh sát; công an
💂 lính gác; vệ binh
👷 công nhân; xây dựng; thợ
🤴 hoàng tử
👸 công chúa
🎅 ông già noel; noel; giáng sinh
🤶 bà noel; giáng sinh
🧙 phù thủy; pháp sư; thầy phù thủy
🧛 ma cà rồng; dracula
🧟 xác sống; zombie
👼 thiên thần; em bé thiên thần
💃 nhảy múa; nữ nhảy; khiêu vũ
🕺 nhảy; nam nhảy; disco
🐶 chó; con chó; cún; mặt chó
🐱 mèo; con mèo; mặt mèo
🐭 chuột; con chuột
🐹 chuột hamster; hamster
🐰 thỏ; con thỏ
🦊 cáo; con cáo
🐻 gấu; con gấu
🐼 gấu trúc; panda
🐨 gấu túi; koala
🐯 hổ; cọp; con hổ; mặt hổ
🦁 sư tử
🐮 bò; con bò; mặt bò
🐷 heo; lợn; con heo; mặt heo
🐸 ếch; con ếch; cóc
🐵 khỉ; mặt khỉ
🙈 khỉ bịt mắt; không nhìn; xấu hổ
🙉 khỉ bịt tai; không nghe
🙊 khỉ bịt miệng; không nói; lỡ lời
🐒 khỉ; con khỉ
🐔 gà; con gà
🐧 chim cánh cụt
🐦 chim; con chim
🦆 vịt; con vịt
🦅 đại bàng; chim ưng
🦉 cú; cú mèo; con cú
🐺 sói; chó sói
🐗 lợn rừng; heo rừng
🐴 ngựa; mặt ngựa
🦄 kỳ lân; unicorn
🐝 ong; con ong; mật ong
🐛 sâu; con sâu; sâu bướm
🦋 bướm; con bướm
🐌 ốc sên; ốc; chậm
🐞 bọ rùa; bọ cánh cứng; bọ
🐢 rùa; con rùa; chậm
🐍 rắn; con rắn
🐙 bạch tuộc
🦀 cua; con cua
🐠 cá; cá nhiệt đới
🐬 cá heo
🐳 cá voi; voi biển
🦈 cá mập
🐊 cá sấu
🐘 voi; con voi
🦒 hươu cao cổ; hươu
🐑 cừu; con cừu
🐕 chó; con chó
🐈 mèo; con mèo
🐇 thỏ; con thỏ
🌵 xương rồng; cây xương rồng; sa mạc
🎄 cây thông; thông noel; giáng sinh; noel
🌲 cây thông; thông; cây xanh
🌳 cây; cây lớn; cây xanh
🌴 cây dừa; cọ; dừa; nhiệt đới
🌱 mầm; cây non; mầm cây
🌿 thảo mộc; lá; cỏ; cây
🍀 cỏ ba lá; cỏ bốn lá; may mắn
🍁 lá phong; lá; mùa thu
🍂 lá rụng; lá khô; mùa thu
🌺 hoa dâm bụt; hoa; hoa nhiệt đới
🌻 hoa hướng dương; hướng dương; hoa
🌹 hoa hồng; hồng; hoa; tình yêu
🌷 hoa tulip; tulip; hoa
🌸 hoa anh đào; anh đào; hoa đào; hoa
💐 bó hoa; hoa; tặng hoa
🍄 nấm; cây nấm
🌍 trái đất; địa cầu; thế giới; châu phi
🌙 trăng; trăng lưỡi liềm; mặt trăng; đêm
⭐ ngôi sao; sao; sao vàng
🌟 sao sáng; lấp lánh; ngôi sao; sao
🌈 cầu vồng; bảy sắc
🔥 lửa; cháy; nóng; hot; ngọn lửa
💧 giọt nước; nước; giọt
🌊 sóng; sóng biển; biển; đại dương
🍏 táo xanh; táo; trái cây
🍎 táo đỏ; táo; quả táo; trái cây
🍐 lê; quả lê
🍊 cam; quýt; quả cam
🍋 chanh; quả chanh
🍌 chuối; quả chuối
🍉 dưa hấu; quả dưa hấu
🍇 nho; chùm nho
🍓 dâu tây; dâu; quả dâu
🍈 dưa; dưa lưới; dưa gang
🍒 anh đào; cherry; quả cherry
🍑 đào; quả đào; mông
🍍 dứa; thơm; khóm
🥥 dừa; quả dừa
🥝 kiwi; quả kiwi
🍅 cà chua; quả cà chua
🥑 bơ; quả bơ
🍆 cà tím; quả cà
🥔 khoai tây; khoai
🥕 cà rốt; củ cà rốt
🌽 ngô; bắp; bắp ngô
🥒 dưa chuột; dưa leo
🥦 súp lơ xanh; bông cải xanh; rau
🍞 bánh mì; ổ bánh mì; mì lát
🥐 bánh sừng bò; croissant; bánh
🥖 bánh mì baguette; bánh mì dài; bánh mì
🧀 phô mai; pho mát; miếng phô mai
🍳 trứng chiên; trứng ốp la; trứng; chảo
🥞 bánh kếp; pancake; bánh
🥓 thịt xông khói; bacon
🍗 đùi gà; gà; thịt gà; gà rán
🍖 thịt; xương thịt; đùi thịt
🌭 xúc xích; hot dog; bánh mì kẹp xúc xích
🍔 hamburger; bánh mì kẹp thịt; burger
🍟 khoai tây chiên; khoai chiên; đồ ăn nhanh
🍕 pizza; bánh pizza
🥪 bánh mì kẹp; sandwich; bánh sandwich
🌮 taco; bánh taco
🌯 burrito; bánh cuộn
🥗 salad; rau trộn; xà lách
🍝 mì ý; spaghetti; mì
🍜 mì; phở; bún; tô mì; mì gói; ramen
🍲 nồi lẩu; lẩu; nồi; súp; canh
🍛 cà ri; cơm cà ri
🍣 sushi; cơm cuộn
🍱 cơm hộp; hộp cơm; bento
🥟 bánh bao; há cảo; sủi cảo; bánh xếp
🍤 tôm chiên; tôm; tôm tempura
🍙 cơm nắm; nắm cơm; onigiri
🍚 cơm; bát cơm; chén cơm
🍢 chả viên; xiên; oden
🍡 bánh dango; xiên bánh; dango
🍦 kem; kem ốc quế; kem cây
🍧 kem đá bào; đá bào; kem
🍨 kem ly; kem; kem lạnh
🍩 bánh donut; donut; bánh vòng
🍪 bánh quy; cookie; bánh
🎂 bánh sinh nhật; sinh nhật; bánh kem; bánh
🍰 bánh ngọt; miếng bánh; bánh kem
🧁 bánh cupcake; cupcake; bánh nhỏ
🍫 sô cô la; chocolate; thanh sô cô la
🍬 kẹo; viên kẹo
🍭 kẹo mút; kẹo; kẹo que
🍮 bánh flan; flan; pudding; caramen
🍯 mật ong; hũ mật ong; mật
🍼 bình sữa; sữa; em bé
🥛 ly sữa; sữa; cốc sữa
☕ cà phê; cafe; tách cà phê; trà nóng; nóng
🍵 trà; chén trà; trà xanh
🍶 rượu sake; sake; rượu
🍺 bia; cốc bia; ly bia; nhậu
🍻 cụng ly bia; cạn ly; bia; nhậu; cụng ly
🥂 cụng ly; sâm panh; champagne; chúc mừng
🍷 rượu vang; vang đỏ; ly rượu
🍸 cocktail; ly cocktail; rượu
🍹 nước trái cây nhiệt đới; cocktail nhiệt đới; sinh tố; nước giải khát
🚗 ô tô; xe hơi; xe; xe con
🚕 taxi; xe taxi; xe
🚙 xe suv; xe địa hình; xe
🚌 xe buýt; xe bus; xe khách
🚎 xe điện bus; xe buýt điện
🏎️ xe đua; xe thể thao; đua xe
🚓 xe cảnh sát; công an; xe công an
🚑 xe cứu thương; cấp cứu
🚒 xe cứu hỏa; cứu hỏa; chữa cháy
🚚 xe tải; xe chở hàng; giao hàng
🚜 máy kéo; xe nông nghiệp; nông dân
🏍️ xe máy; mô tô; xe moto
🚲 xe đạp
🛴 xe trượt scooter; scooter; xe đẩy
🚨 đèn cảnh sát; còi báo động; cảnh báo; đèn báo
🚔 xe cảnh sát đến; xe công an; cảnh sát
🚍 xe buýt đến; xe buýt; bus
🚘 ô tô đến; xe hơi; xe
🚖 taxi đến; taxi
🚡 cáp treo; cáp
🚠 cáp treo núi; cáp treo
🚟 tàu treo; đường ray treo
🚃 toa tàu; tàu hỏa; tàu
🚋 xe điện; tàu điện; xe điện bánh sắt
🚞 tàu núi; tàu leo núi
🚝 tàu một ray; monorail
🚄 tàu cao tốc; tàu siêu tốc; tàu
🚅 tàu cao tốc đầu đạn; tàu siêu tốc; shinkansen
🚆 tàu hỏa; tàu; tàu điện
🚇 tàu điện ngầm; metro
🚊 tàu điện nhẹ; xe điện
🚉 nhà ga; ga tàu; ga
✈️ máy bay; chuyến bay; bay
🛫 máy bay cất cánh; cất cánh
🛬 máy bay hạ cánh; hạ cánh
🚀 tên lửa; phóng; tàu vũ trụ; vũ trụ
🛸 đĩa bay; ufo; người ngoài hành tinh
🚁 trực thăng
🛶 thuyền độc mộc; thuyền; xuồng; ca nô
⛵ thuyền buồm; thuyền; biển
🚤 xuồng máy; ca nô; thuyền máy
🚢 tàu thủy; tàu; tàu biển
⚓ neo; mỏ neo; tàu
⛽ trạm xăng; xăng; cây xăng; đổ xăng
🚧 xây dựng; công trường; rào chắn; cảnh báo
🚦 đèn giao thông; đèn đỏ; đèn xanh
🗺️ bản đồ; bản đồ thế giới; du lịch
🗽 tượng nữ thần tự do; mỹ; new york
🗼 tháp tokyo; tháp; tháp eiffel
🏰 lâu đài; thành
🏯 lâu đài nhật bản; lâu đài
🏟️ sân vận động; sân bóng
🎡 vòng quay; đu quay; công viên
🎢 tàu lượn; tàu lượn siêu tốc; công viên
🎠 ngựa quay; vòng quay ngựa; công viên
⛲ đài phun nước; vòi phun
🏖️ bãi biển; biển; bờ biển; du lịch; ô che nắng
🏝️ đảo; đảo hoang; hòn đảo
🏜️ sa mạc; cát
🌋 núi lửa
⛰️ núi; ngọn núi
🏔️ núi tuyết; núi cao; núi
🗻 núi phú sĩ; phú sĩ; núi
🏕️ cắm trại; lều; trại
⛺ lều; cắm trại; lều trại
🏠 nhà; ngôi nhà; về nhà
🏡 nhà vườn; nhà có vườn; nhà
🏢 tòa nhà; văn phòng; công ty
🏥 bệnh viện; y tế
🏦 ngân hàng
🏨 khách sạn
🏫 trường học; trường
🌅 bình minh; mặt trời mọc; hoàng hôn; biển
🌆 hoàng hôn thành phố; thành phố; chiều tối
🌃 đêm sao; thành phố ban đêm; đêm
🌉 cầu ban đêm; cây cầu; cầu
⚽ bóng đá; quả bóng; đá bóng
🏀 bóng rổ; quả bóng rổ
🏈 bóng bầu dục; bóng bầu dục mỹ
⚾ bóng chày
🥎 bóng mềm; softball
🎾 tennis; quần vợt; bóng tennis
🏐 bóng chuyền
🏉 bóng bầu dục; rugby
🎱 bi-a; bi a; bida; bi số 8
🏓 bóng bàn; ping pong
🏸 cầu lông; vợt cầu lông
🥅 khung thành; lưới; gôn
🏒 khúc côn cầu; hockey
🏑 khúc côn cầu trên cỏ; hockey
🏏 cricket; bóng gậy
⛳ gôn; golf; lỗ gôn; sân golf
🏹 cung tên; bắn cung; cung
🎣 câu cá; cần câu; cá
🥊 găng tay đấm bốc; quyền anh; boxing; đấm
🥋 võ phục; võ; judo; karate
🎽 áo chạy; áo thể thao; chạy bộ
⛸️ giày trượt băng; trượt băng
🥌 đá curling; curling
🛷 xe trượt tuyết; trượt tuyết
🎿 ván trượt tuyết; trượt tuyết; scy
🏂 trượt ván tuyết; snowboard
🏋️ cử tạ; tập tạ; gym; thể hình
🤼 đấu vật; vật
🤸 nhào lộn; thể dục dụng cụ; lộn
🤺 đấu kiếm; kiếm
🏇 đua ngựa; cưỡi ngựa
🧘 thiền; yoga; ngồi thiền
🏄 lướt sóng; lướt ván
🏊 bơi; bơi lội
🚣 chèo thuyền; chèo
🧗 leo núi; leo
🚴 đạp xe; đua xe đạp
🏆 cúp; cúp vàng; chiến thắng; vô địch; giải thưởng
🥇 huy chương vàng; nhất; hạng nhất; vàng
🥈 huy chương bạc; nhì; hạng nhì; bạc
🥉 huy chương đồng; ba; hạng ba; đồng
🏅 huy chương; giải thưởng
🎖️ huân chương; quân hàm; huy chương
🎗️ ruy băng; ruy băng nhắc nhở; nơ
🎫 vé; vé vào cửa
🎟️ vé vào cổng; vé; vé mời
🎪 lều xiếc; xiếc; rạp xiếc
🎭 kịch; mặt nạ; sân khấu; nghệ thuật
🎨 bảng màu; vẽ; hội họa; nghệ thuật
🎬 bảng quay phim; phim; điện ảnh; clapper
🎤 micro; hát; karaoke; ca hát
🎧 tai nghe; nghe nhạc; nhạc
🎼 bản nhạc; nốt nhạc; nhạc
🎹 đàn piano; piano; đàn phím; keyboard
🥁 trống; đánh trống
🎷 kèn saxophone; saxophone; kèn
🎺 kèn trumpet; kèn; trumpet
🎸 đàn guitar; guitar; ghi ta
🎻 vĩ cầm; violin; đàn violin
🎲 xúc xắc; game; trò chơi; đổ xúc xắc
♟️ cờ vua; quân tốt; cờ
🎯 đích; bia; trúng đích; mục tiêu
🎳 bowling; bóng bowling; ném bowling
🎮 tay cầm; chơi game; game; máy chơi game
🎰 máy đánh bạc; slot; cá cược
🧩 mảnh ghép; xếp hình; ghép hình; puzzle
⌚ đồng hồ đeo tay; đồng hồ; giờ
📱 điện thoại; điện thoại di động; smartphone
💻 máy tính xách tay; laptop; máy tính
⌨️ bàn phím; phím
🖥️ máy tính để bàn; màn hình; máy tính
🖨️ máy in; in
🖱️ chuột máy tính; chuột
💽 đĩa mềm minidisc; đĩa
💾 đĩa mềm; lưu; save; đĩa
💿 đĩa cd; cd; đĩa quang
📀 đĩa dvd; dvd; đĩa
📷 máy ảnh; chụp ảnh; camera
📸 máy ảnh có đèn flash; chụp ảnh; flash
📹 máy quay; quay phim; video
🎥 máy quay phim; phim; điện ảnh
📞 ống nghe; điện thoại; gọi điện
☎️ điện thoại bàn; điện thoại cố định
📺 tivi; truyền hình; ti vi
📻 radio; đài
🎙️ micro phòng thu; mic; thu âm
⏰ đồng hồ báo thức; báo thức; giờ
⏳ đồng hồ cát; chờ; thời gian
📡 ăng ten; vệ tinh; anten
🔋 pin; sạc pin; năng lượng
🔌 phích cắm; ổ cắm; điện
💡 bóng đèn; ý tưởng; sáng kiến; đèn
🔦 đèn pin; đèn
🕯️ nến; cây nến
💸 tiền bay; mất tiền; tiền; tiêu tiền
💵 tiền đô la; đô; đô la; tiền
💴 tiền yên; yên nhật; tiền
💶 tiền euro; euro; tiền
💷 tiền bảng anh; bảng; tiền
💰 túi tiền; tiền; giàu; kho báu
💳 thẻ tín dụng; thẻ; thẻ ngân hàng; thanh toán
💎 kim cương; đá quý; ngọc
🔧 cờ lê; sửa chữa; dụng cụ
🔨 búa; đóng
⚒️ búa và cuốc; công cụ
🛠️ dụng cụ sửa chữa; búa cờ lê; cài đặt
⛏️ cuốc; đào
🔩 ốc vít; bu lông; đinh ốc
⚙️ bánh răng; cài đặt; cấu hình
🔫 súng nước; súng
💣 bom; nổ
🔪 dao; con dao
🗡️ dao găm; kiếm
🛡️ khiên; lá chắn; bảo vệ
🚬 thuốc lá; hút thuốc
🔮 quả cầu pha lê; bói; tiên tri; phép thuật
💈 cột hiệu cắt tóc; tiệm cắt tóc; hớt tóc
🔭 kính thiên văn; thiên văn
🔬 kính hiển vi; khoa học
💊 viên thuốc; thuốc; dược
💉 ống tiêm; tiêm; vắc xin; vaccine
🌡️ nhiệt kế; sốt; nhiệt độ
🚽 bồn cầu; toilet; nhà vệ sinh; vệ sinh
🚿 vòi sen; tắm; tắm rửa
🛁 bồn tắm; tắm
🔑 chìa khóa; khóa; chìa
🗝️ chìa khóa cổ; chìa khóa
🚪 cửa; cánh cửa
🛋️ ghế sofa; sofa; đi văng; ghế
🛏️ giường; giường ngủ; ngủ
🎁 hộp quà; quà; quà tặng; tặng
🎈 bóng bay; bóng; sinh nhật; tiệc
🎀 nơ; ruy băng; nơ hồng
✉️ phong bì; thư; email; thư điện tử
📦 hộp; gói hàng; kiện hàng; giao hàng
📝 ghi chú; viết; bút; ghi chép
📁 thư mục; tệp; folder
📅 lịch; ngày; lịch ngày
📌 ghim; đinh ghim; ghim lại
📎 kẹp giấy; đính kèm; kẹp
✂️ kéo; cắt
🔒 khóa; đã khóa; bảo mật
🔓 mở khóa; mở; ổ khóa mở
❤️ trái tim; tim; yêu; tình yêu; tim đỏ
🧡 tim cam; trái tim cam; tim
💛 tim vàng; trái tim vàng; tim
💚 tim xanh lá; trái tim xanh; tim
💙 tim xanh dương; trái tim xanh; tim
💜 tim tím; trái tim tím; tim
🖤 tim đen; trái tim đen; tim
💔 tim vỡ; trái tim tan vỡ; chia tay; buồn
❣️ dấu chấm than trái tim; tim; yêu
💕 hai trái tim; hai tim; yêu
💞 tim xoay; tim quay; yêu
💓 tim đập; trái tim đập; nhịp tim
💗 tim to dần; tim phát triển; yêu
💖 tim lấp lánh; tim sáng; yêu
💘 tim mũi tên; thần tình yêu; cupid; yêu
💝 tim ruy băng; quà tim; yêu
☮️ hòa bình; biểu tượng hòa bình
✝️ thập giá; chúa; cây thánh giá
☪️ trăng lưỡi liềm; hồi giáo; ngôi sao
☯️ âm dương
♈ bạch dương; cung hoàng đạo
♉ kim ngưu; cung hoàng đạo
♊ song tử; cung hoàng đạo
♋ cự giải; cung hoàng đạo
♌ sư tử; cung hoàng đạo
♍ xử nữ; cung hoàng đạo
♎ thiên bình; cung hoàng đạo
♏ bọ cạp; thần nông; cung hoàng đạo
♐ nhân mã; cung hoàng đạo
♑ ma kết; cung hoàng đạo
♒ bảo bình; cung hoàng đạo
♓ song ngư; cung hoàng đạo
⛎ xà phu; cung hoàng đạo
🔀 xáo trộn; trộn bài hát; shuffle
🔁 lặp lại; lặp; repeat
🔂 lặp lại một lần; lặp một bài
▶️ phát; chơi; play; nút phát
⏩ tua nhanh; tiến nhanh; nhanh
⏪ tua lại; lùi nhanh
◀️ lùi; quay lại; nút lùi
🔼 lên; mũi tên lên; tăng
🔽 xuống; mũi tên xuống; giảm
⏸️ tạm dừng; dừng; pause
⏹️ dừng; stop; dừng lại
⏺️ ghi; ghi âm; record
♀️ nữ; giới tính nữ; biểu tượng nữ
♂️ nam; giới tính nam; biểu tượng nam
✖️ nhân; dấu nhân; dấu nhân x
➕ cộng; dấu cộng; thêm
➖ trừ; dấu trừ; bớt
➗ chia; dấu chia
♾️ vô cực; vô hạn
‼️ hai dấu chấm than; cảnh báo; quan trọng
⁉️ chấm than hỏi; ngạc nhiên
❓ dấu hỏi; hỏi; câu hỏi; hỏi đỏ
❔ dấu hỏi trắng; hỏi; câu hỏi
❕ dấu chấm than trắng; chấm than
❗ dấu chấm than; chấm than; quan trọng; cảnh báo
〰️ dấu lượn sóng; sóng
♻️ tái chế; môi trường
⚜️ hoa huệ; hoa bách hợp
🔱 đinh ba; ba lưỡi
✅ dấu tích; đã xong; hoàn thành; đúng; ok
☑️ ô tích; hộp đánh dấu; chọn
✔️ dấu tích; đúng; xong
❌ dấu x; sai; hủy; không; xóa
❎ nút x; sai; hủy
➰ vòng xoắn; vòng lặp
➿ vòng xoắn kép; vòng lặp đôi
⭕ vòng tròn đỏ; vòng tròn; đúng
🔴 hình tròn đỏ; chấm đỏ; đỏ
🔵 hình tròn xanh; chấm xanh; xanh dương
⚫ hình tròn đen; chấm đen; đen
⚪ hình tròn trắng; chấm trắng; trắng
🔶 hình thoi cam; thoi cam
🔷 hình thoi xanh; thoi xanh
©️ bản quyền; copyright
®️ đã đăng ký; thương hiệu
™️ nhãn hiệu; thương hiệu
🇻🇳 cờ việt nam; việt nam; vn
🇺🇸 cờ mỹ; hoa kỳ; mỹ; usa
🇬🇧 cờ anh; vương quốc anh; anh; uk
🇯🇵 cờ nhật; nhật bản; nhật
🇰🇷 cờ hàn quốc; hàn quốc; hàn
🇨🇳 cờ trung quốc; trung quốc
🇹🇭 cờ thái lan; thái lan
🇸🇬 cờ singapore; singapore
🇲🇾 cờ malaysia; malaysia
🇮🇩 cờ indonesia; indonesia
🇵🇭 cờ philippines; philippines; phi
🇮🇳 cờ ấn độ; ấn độ
🇫🇷 cờ pháp; pháp
🇩🇪 cờ đức; đức
🇮🇹 cờ ý; ý; italia
🇪🇸 cờ tây ban nha; tây ban nha
🇵🇹 cờ bồ đào nha; bồ đào nha
🇷🇺 cờ nga; nga
🇺🇦 cờ ukraina; ukraina
🇵🇱 cờ ba lan; ba lan
🇳🇱 cờ hà lan; hà lan
🇧🇪 cờ bỉ; bỉ
🇨🇭 cờ thụy sĩ; thụy sĩ
🇸🇪 cờ thụy điển; thụy điển
🇳🇴 cờ na uy; na uy
🇩🇰 cờ đan mạch; đan mạch
🇫🇮 cờ phần lan; phần lan
🇬🇷 cờ hy lạp; hy lạp
🇹🇷 cờ thổ nhĩ kỳ; thổ nhĩ kỳ
🇮🇪 cờ ireland; ireland; ai len
🇦🇹 cờ áo; áo
🇨🇿 cờ séc; séc; cộng hòa séc
🇭🇺 cờ hungary; hungary
🇷🇴 cờ romania; romania
🇦🇺 cờ úc; úc; australia
🇳🇿 cờ new zealand; new zealand
🇨🇦 cờ canada; canada
🇲🇽 cờ mexico; mexico
🇧🇷 cờ brazil; brazil
🇦🇷 cờ argentina; argentina
🇨🇱 cờ chile; chile
🇨🇴 cờ colombia; colombia
🇵🇪 cờ peru; peru
🇪🇬 cờ ai cập; ai cập
🇿🇦 cờ nam phi; nam phi
🇳🇬 cờ nigeria; nigeria
🇰🇪 cờ kenya; kenya
🇲🇦 cờ ma rốc; ma rốc
🇸🇦 cờ ả rập xê út; ả rập xê út; ả rập
🇦🇪 cờ các tiểu vương quốc ả rập; uae; dubai
🇮🇱 cờ israel; israel
🇵🇰 cờ pakistan; pakistan
🇧🇩 cờ bangladesh; bangladesh
🇱🇦 cờ lào; lào
🇰🇭 cờ campuchia; campuchia; cam
🇲🇲 cờ myanmar; myanmar; miến điện
🇹🇼 cờ đài loan; đài loan
🇭🇰 cờ hồng kông; hồng kông
🏁 cờ đích; cờ ca rô; cờ đua; về đích
🚩 cờ đỏ; cờ tam giác; cờ
🏳️ cờ trắng; đầu hàng
🏴 cờ đen; cờ
"""
