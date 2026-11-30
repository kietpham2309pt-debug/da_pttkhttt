package vn.edu.huit.pttk.diengiadung.nghiepvu.g5;

public final class DocSoTien {

    private static final String[] SO = {"không", "một", "hai", "ba", "bốn", "năm", "sáu", "bảy", "tám", "chín"};
    private static final String[] HANG = {"", " nghìn", " triệu", " tỷ", " nghìn tỷ", " triệu tỷ"};

    private DocSoTien() {
    }

    public static String doc(long soTien) {
        if (soTien == 0) {
            return "Không đồng";
        }
        boolean am = soTien < 0;
        long n = Math.abs(soTien);
        StringBuilder kq = new StringBuilder();
        int hang = 0;
        boolean coNhomCaoHon;
        while (n > 0) {
            int nhom = (int) (n % 1000);
            n /= 1000;
            coNhomCaoHon = n > 0;
            if (nhom > 0) {
                String chu = docBaSo(nhom, coNhomCaoHon) + HANG[hang];
                kq.insert(0, kq.length() == 0 ? chu : chu + " ");
            }
            hang++;
        }
        String s = (am ? "âm " : "") + kq.toString().trim() + " đồng";
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    private static String docBaSo(int so, boolean docDu) {
        int tram = so / 100;
        int chuc = (so % 100) / 10;
        int donVi = so % 10;
        StringBuilder sb = new StringBuilder();
        if (tram > 0 || docDu) {
            sb.append(SO[tram]).append(" trăm");
            if (chuc == 0 && donVi > 0) {
                sb.append(" lẻ");
            }
        }
        if (chuc > 1) {
            sb.append(' ').append(SO[chuc]).append(" mươi");
            if (donVi == 1) {
                sb.append(" mốt");
            } else if (donVi == 4) {
                sb.append(" tư");
            } else if (donVi == 5) {
                sb.append(" lăm");
            } else if (donVi > 0) {
                sb.append(' ').append(SO[donVi]);
            }
        } else if (chuc == 1) {
            sb.append(" mười");
            if (donVi == 5) {
                sb.append(" lăm");
            } else if (donVi > 0) {
                sb.append(' ').append(SO[donVi]);
            }
        } else if (donVi > 0) {
            sb.append(' ').append(SO[donVi]);
        }
        return sb.toString().trim();
    }
}
