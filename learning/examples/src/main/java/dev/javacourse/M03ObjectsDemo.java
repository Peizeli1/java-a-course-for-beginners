package dev.javacourse;

/** 第 09～12 课：对象、不变量、记录类与密封类型。 */
public final class M03ObjectsDemo {
    sealed interface BorrowResult permits Available, AlreadyBorrowed {
    }

    record Available(String copyId) implements BorrowResult {
    }

    record AlreadyBorrowed(String copyId, String memberId) implements BorrowResult {
    }

    static final class BookCopy {
        private final String id;
        private final String title;
        private String borrower;

        BookCopy(String id, String title) {
            if (id == null || id.isBlank() || title == null || title.isBlank()) {
                throw new IllegalArgumentException("馆藏编号和书名不能为空");
            }
            this.id = id;
            this.title = title;
        }

        BorrowResult lendTo(String memberId) {
            if (memberId == null || memberId.isBlank()) {
                throw new IllegalArgumentException("会员编号不能为空");
            }
            if (borrower != null) {
                return new AlreadyBorrowed(id, borrower);
            }
            borrower = memberId.strip();
            return new Available(id);
        }
    }

    static String describe(BorrowResult result) {
        return switch (result) {
            case Available available -> "可借：" + available.copyId();
            case AlreadyBorrowed taken -> taken.copyId() + " 已被 " + taken.memberId() + " 借出";
        };
    }

    public static void main(String[] args) {
        BookCopy copy = new BookCopy("C-1", "Java 入门");
        System.out.println(describe(copy.lendTo("M-1")));
        System.out.println(describe(copy.lendTo("M-2")));
    }
}
