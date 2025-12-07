package controller;

import model.*;
import dao.*;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class LibraryController {
    private BookDAO bookDAO;
    private MemberDAO memberDAO;
    private LibrarianDAO librarianDAO;
    private BorrowDAO borrowDAO;
    private static final Logger logger = Logger.getLogger(LibraryController.class.getName());

    public LibraryController() {
        bookDAO = new BookDAO();
        memberDAO = new MemberDAO();
        librarianDAO = new LibrarianDAO();
        borrowDAO = new BorrowDAO();
    }
    
    // Book operations
    public boolean addBook(Book book) {
        return bookDAO.insertBook(book);
    }
    
    public List<Book> getAllBooks() {
        return bookDAO.getAllBooks();
    }
    
    public Book getBookById(int id) {
        return bookDAO.getBookById(id);
    }
    
    public List<Book> searchBooks(String keyword) {
        return bookDAO.searchBooks(keyword);
    }
    
    public boolean updateBook(Book book) {
        return bookDAO.updateBook(book);
    }
    
    public boolean deleteBook(int id) {
        return bookDAO.deleteBook(id);
    }
    
    // Member operations
    public boolean addMember(Member member) {
        return memberDAO.insertMember(member);
    }
    
    public List<Member> getAllMembers() {
        return memberDAO.getAllMembers();
    }
    
    public Member getMemberById(int id) {
        return memberDAO.getMemberById(id);
    }
    
    public Member getMemberByCode(String memberCode) {
        return memberDAO.getMemberByCode(memberCode);
    }
    
    public List<Member> searchMembers(String keyword) {
        return memberDAO.searchMembers(keyword);
    }
    
    public boolean updateMember(Member member) {
        return memberDAO.updateMember(member);
    }
    
    public boolean deleteMember(int id) {
        return memberDAO.deleteMember(id);
    }
    
    // Librarian operations
    public Librarian authenticateLibrarian(String username, String password) {
        return librarianDAO.authenticate(username, password);
    }
    
    public List<Librarian> getAllLibrarians() {
        return librarianDAO.getAllLibrarians();
    }
    
    public Librarian getLibrarianById(int id) {
        return librarianDAO.getLibrarianById(id);
    }
    
    public boolean addLibrarian(Librarian librarian) {
        return librarianDAO.insertLibrarian(librarian);
    }
    
    public boolean updateLibrarian(Librarian librarian) {
        return librarianDAO.updateLibrarian(librarian);
    }
    
    public boolean deleteLibrarian(int id) {
        return librarianDAO.deleteLibrarian(id);
    }
    
    // Added missing method
    public List<Librarian> searchLibrarians(String keyword) {
        return librarianDAO.searchLibrarians(keyword);
    }
    
    // Borrow operations
    public boolean borrowBook(Borrow borrow) {
        return borrowDAO.insertBorrow(borrow);
    }
    
    public List<Borrow> getAllBorrows() {
        return borrowDAO.getAllBorrows();
    }
    
    public List<Borrow> getActiveBorrows() {
        return borrowDAO.getActiveBorrows();
    }
    
    public List<Borrow> getBorrowsByMemberId(int memberId) {
        return borrowDAO.getBorrowsByMemberId(memberId);
    }
    
    public Borrow getBorrowById(int id) {
        return borrowDAO.getBorrowById(id);
    }
    
    public boolean returnBook(int borrowId, java.time.LocalDate returnDate, double fineAmount) {
        return borrowDAO.returnBook(borrowId, returnDate, fineAmount);
    }
    
    public boolean updateBorrow(Borrow borrow) {
        return borrowDAO.updateBorrow(borrow);
    }
}