import java.util.Arrays;
import java.util.Scanner;

interface ILendable {
    void checkOut(); //대출
    void checkIn(); //반납
}

abstract class Book implements ILendable {
    //protected라서 상속받은 자식 클래스에서 접근 가능함
    protected String title;
    protected String author;
    protected String bookId;
    protected boolean isAvailable;
    protected static int itemCount = 0;

    public Book() {
        this.bookId = "B" + (++itemCount);
        this.isAvailable = true;
    }

    public String getTitle(){
        return title;
    }
    public String getBookId() {
        return bookId;
    }
    public boolean isAvailable() {
        return isAvailable;
    }

    public abstract String getDetails(); //자식 메서드에서 반드시 구현해야할 추상 메서드임

    @Override
    public void checkOut() {
        if (isAvailable) {
            isAvailable = false;
            System.out.println("[" + title + "] 도서가 대출 처리 되었습니다.");
        } else {
            System.out.println("이미 대출 중인 도서입니다.");
        }
    }

    @Override 
    public void checkIn() {
        isAvailable = true;
        System.out.println("[" + title + "] 도서가 대출 처리 되었습니다.");
    }
}

//상속 받은 소설 클래스
class Novel extends Book {
    private String genre;

    public Novel(String title, String author, String genre) {
        this.title = title;
        this.author = author;
        this.genre = genre;
    }

    @Override
    public String getDetails() {
        String state = "";
        if (isAvailable) {
            state = "O";
        } else {
            state = "X";
        }

        return "[소설] ID:" + bookId + " | 제목:" + title + " | 저자:" + author + " | 장르:" + genre + " | 대출가능:" + state;
    }
}

//상속받은 잡지 클래스
class Magazine extends Book {
    private int issueMonth;

    public Magazine(String title, String author, int issueMonth) {
        this.title = title;
        this.author = author;
        this.issueMonth = issueMonth;
    }

    @Override
    public String getDetails() {
        String state = "";
        if (isAvailable) {
            state = "O";
        } else {
            state = "X";
        }

        return "[잡지] ID:" + bookId + " | 제목:" + title + " | 저자:" + author + " | " + issueMonth + " | 대출가능:" + state;
    }
}

class Dictionary extends Book {
    public Dictionary(String title, String author) {
        this.title = title;
        this.author = author;
        
    }

    @Override
    public String getDetails() {
        String state = "";
        if (isAvailable) {
            state = "O";
        } else {
            state = "X";
        }

        return "[사전] ID:" + bookId + " | 제목:" + title + " | 저자:" + author + " | 대출 가능:" + state; 
    }
}
//회원 클래스
class Member {
    private String memberId;
    private String name;
    private Book[] borrowedBooks;
    private int borrowedCount = 0;

    private static int memberCount = 0;

    public Member(String name) {
        this.name = name;
        memberCount++;
        this.memberId = "KWM" + memberCount;

        this.borrowedBooks = new Book[5];
    }

    public String getMemberId() {
        return memberId;
    }
    public String getName() {
        return name;
    }

    // Book 클래스로 만든 객체를 줘야함
    public void borrowBook(Book book) {
        if (borrowedCount >= borrowedBooks.length) {
            System.out.println("더 이상 책을 빌릴 수 없습니다. (최대 " + borrowedBooks.length + "권)");
            return;
        }

        borrowedBooks[borrowedCount] = book;
        borrowedCount++;
    }

    public void returnBook(Book book) {
        for (int i = 0; i < borrowedCount; i++) {
            if (borrowedBooks[i] == book) {
                for (int j = i; j < borrowedCount - 1; j++) {
                    borrowedBooks[j] = borrowedBooks[j + 1];
                }
                borrowedBooks[borrowedCount - 1] = null;
                borrowedCount--;
                return;
            }
        }
    }
}

class Library {
    private Book[] allBooks;
    private int bookCount = 0;

    private Member[] allMembers;
    private int memberCount = 0;

    public Library() {
        allBooks = new Book[5];
        allMembers = new Member[5];
    }

    public void addBook(Book book) {
        if (bookCount == allBooks.length) {
            System.out.println("[알림] 책장이 꽉 차서 크기를 늘립니다: " + allBooks.length + " -> " + (allBooks.length + 5));
            allBooks = Arrays.copyOf(allBooks, allBooks.length + 5);
        }

        allBooks[bookCount] = book;
        bookCount++;
        System.out.println("도서 등록 완료: " + book.getTitle());
    }

    public void registerMember(Member member) {
        if (memberCount == allMembers.length) {
            System.out.println("[알림] 회원 명부가 꽉 차서 크기를 늘립니다.");
            allMembers = Arrays.copyOf(allMembers, allMembers.length + 5);
        }

        allMembers[memberCount] = member;
        memberCount++;
        System.out.println("회원 등록 완료: " + member.getName()  + " | 회원ID: " + member.getMemberId());
    }

    public void printAllBooks() {
        System.out.println("\n=== 전체 도서 목록 ===");
        for (int i=0; i<bookCount; i++) {
            System.out.println(allBooks[i].getDetails());
        }
    }

    public void lendBook(String memberId, String bookTitle) {
        Member member = findMember(memberId);
        Book book = findBook(bookTitle);

        if (member == null) {
            System.out.println("오류: 회원을 찾을 수 없습니다.");
            return;
        }
        if (book == null) {
            System.out.println("오류: 도서를 찾을 수 없습니다.");
            return;
        }
        if (book.isAvailable() == false) {
            System.out.println("오류: 이미 대출 중인 도서입니다.");
            return;
        }

        book.checkOut();
        member.borrowBook(book);
        System.out.println("대출 성공!");
    }

    public void returnBook(String memberId, String bookTitle) {
        Member member = findMember(memberId);
        Book book = findBook(bookTitle);

        if (member == null || book == null) {
            System.out.println("오류: 정보를 찾을 수 없습니다.");
            return;
        }

        book.checkIn();
        member.returnBook(book);
        System.out.println("반납 성공!");
    }

    private Book findBook(String title) {
        for (int i=0; i<bookCount; i++) {
            if (allBooks[i].getTitle().equals(title)) {
                return allBooks[i];
            }
        }
        return null;
    }

    private Member findMember(String memberId) {
        for (int i=0; i<memberCount; i++) {
            if (allMembers[i].getMemberId().equals(memberId)) {
                return allMembers[i];
            }
        }
        return null;
    }
}
public class Main {
    public static void main(String[] args) {
        Scanner s = new Scanner(System.in);
        Library lib = new Library();

        lib.addBook(new Novel("해리포터1", "롤링", "판타지"));
        lib.addBook(new Novel("해리포터2", "롤링", "판타지"));
        lib.addBook(new Novel("해리포터3", "롤링", "판타지"));
        lib.addBook(new Novel("해리포터4", "롤링", "판타지"));
        lib.addBook(new Novel("해리포터5", "롤링", "판타지"));

        while (true) {
            System.out.println("\n=== 도서관 시스템 ===");
            System.out.println("1. 도서 등록 | 2. 회원 등록 | 3. 목록 조회");
            System.out.println("4. 대출 하기 | 5. 반납 하기 | 0. 프로그램 종료");
            System.out.print("선택: ");

            int choice = s.nextInt();
            s.nextLine(); //버퍼 제거용

            if (choice == 1) {
                System.out.print("1. 소설 2. 잡지 3. 사전");
                int type = s.nextInt();
                s.nextLine();

                System.out.print("제목: ");
                String t = s.nextLine();
                System.out.print("저자: ");
                String a = s.nextLine();

                if (type == 1) {
                    System.out.print("장르: ");
                    String g = s.nextLine();
                    lib.addBook(new Novel(t, a, g));
                } else if (type == 2) {
                    System.out.print("월: ");
                    int m = s.nextInt();
                    s.nextLine();
                    lib.addBook(new Magazine(t, a, m));
                } else {
                    lib.addBook(new Dictionary(t, a));
                }
            } else if (choice == 2) {
                System.out.print("이름: ");
                String n = s.nextLine();
                lib.registerMember(new Member(n));
            } else if (choice == 3) {
                lib.printAllBooks();
            } else if (choice == 4) {
                System.out.print("회원ID: ");
                String mid = s.nextLine();
                System.out.print("책제목: ");
                String btitle = s.nextLine();
                lib.lendBook(mid, btitle);
            } else if (choice == 5) {
                System.out.print("회원ID: ");
                String mid = s.nextLine();
                System.out.print("책제목: ");
                String btitle = s.nextLine();
                lib.returnBook(mid, btitle);
            } else if (choice == 0) {
                System.out.println("종료합니다.");
                break;
            } else {
                System.out.println("잘못된 번호입니다.");
            }
        }
        s.close();
    }
}