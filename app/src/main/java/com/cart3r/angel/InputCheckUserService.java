
package com.cart3r.angel;

import android.os.Process;
import java.io.File;

public final class InputCheckUserService extends IInputCheckService.Stub {

    public InputCheckUserService() {
        super();
    }

    // Chỉ kiểm tra thông tin và quyền truy cập, không đọc luồng sự kiện chạm.
    @Override
    public String checkInputNodes() {
        StringBuilder out = new StringBuilder();

        out.append("KIỂM TRA INPUT QUA SHIZUKU\n\n");
        out.append("UID của UserService: ")
           .append(Process.myUid())
           .append("\n");

        File dir = new File("/dev/input");

        out.append("/dev/input tồn tại: ")
           .append(dir.exists() ? "CÓ" : "KHÔNG")
           .append("\n");

        out.append("Thư mục đọc được: ")
           .append(dir.canRead() ? "CÓ" : "KHÔNG")
           .append("\n\n");

        File[] files = dir.listFiles();

        if (files == null) {
            out.append("Không liệt kê được các nút input.\n");
        } else {
            boolean found = false;

            for (File file : files) {
                if (file.getName().startsWith("event")) {
                    found = true;

                    out.append(file.getName())
                       .append(" | tồn tại: ")
                       .append(file.exists() ? "CÓ" : "KHÔNG")
                       .append(" | quyền đọc theo UID Shizuku: ")
                       .append(file.canRead() ? "CÓ" : "KHÔNG")
                       .append(" | quyền ghi: ")
                       .append(file.canWrite() ? "CÓ" : "KHÔNG")
                       .append("\n");
                }
            }

            if (!found) {
                out.append("Không tìm thấy event node nào.\n");
            }
        }

        out.append("\nLƯU Ý: Chỉ kiểm tra metadata và quyền truy cập. ")
           .append("Không đọc dữ liệu chạm, không ghi và không phát lại sự kiện.");

        return out.toString();
    }

    @Override
    public void destroy() {
        System.exit(0);
    }
}
