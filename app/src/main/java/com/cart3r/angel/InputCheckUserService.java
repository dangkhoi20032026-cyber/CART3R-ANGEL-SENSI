package com.cart3r.angel;

import android.os.Process;
import java.io.File;

public final class InputCheckUserService extends IInputCheckService.Stub {

    public InputCheckUserService() {
        super();
    }

    @Override
    public String checkInputNodes() {
        StringBuilder out = new StringBuilder();

        out.append("KIỂM TRA INPUT QUA SHIZUKU\n\n");
        out.append("UID: ")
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
            out.append("Không liệt kê được input node.\n");
        } else {
            boolean found = false;

            for (File file : files) {
                if (file.getName().startsWith("event")) {
                    found = true;

                    out.append(file.getName())
                            .append(" | đọc: ")
                            .append(file.canRead() ? "CÓ" : "KHÔNG")
                            .append(" | ghi: ")
                            .append(file.canWrite() ? "CÓ" : "KHÔNG")
                            .append("\n");
                }
            }

            if (!found) {
                out.append("Không tìm thấy event node.\n");
            }
        }

        out.append("\nChỉ kiểm tra metadata và quyền truy cập. ")
                .append("Không đọc, ghi hoặc phát lại sự kiện cảm ứng.");

        return out.toString();
    }

    @Override
    public void destroy() {
        // Không gọi System.exit() để tránh đóng toàn bộ tiến trình ứng dụng.
    }
}
