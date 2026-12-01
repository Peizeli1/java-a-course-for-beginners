package dev.javacourse.library;

public record Loan(String copyId, String memberId) {
    public Loan {
        copyId = Book.requireText(copyId, "馆藏编号");
        memberId = Book.requireText(memberId, "会员编号");
    }
}
