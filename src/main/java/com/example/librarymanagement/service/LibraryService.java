package com.example.librarymanagement.service;

import com.example.librarymanagement.entity.Book;
import com.example.librarymanagement.entity.Issue;
import com.example.librarymanagement.entity.Member;
import com.example.librarymanagement.repository.BookRepository;
import com.example.librarymanagement.repository.IssueRepository;
import com.example.librarymanagement.repository.MemberRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LibraryService {

    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;
    private final IssueRepository issueRepository;

    public LibraryService(BookRepository bookRepository, MemberRepository memberRepository, IssueRepository issueRepository) {
        this.bookRepository = bookRepository;
        this.memberRepository = memberRepository;
        this.issueRepository = issueRepository;
    }

    public List<Book> getAllBooks() { return this.bookRepository.findAll(); }
    public List<Member> getAllMembers() { return this.memberRepository.findAll(); }
    public List<Issue> getAllIssues() { return this.issueRepository.findAll(); }

    @Transactional
    public Book addBook(Book book) {
        if (book.getQuantity() == null || book.getQuantity() < 0) {
            throw new IllegalArgumentException("Book quantity cannot be negative or empty.");
        }
        if (book.getAvailable() == null) {
            book.setAvailable(book.getQuantity());
        }
        if (book.getAvailable() < 0 || book.getAvailable() > book.getQuantity()) {
            throw new IllegalArgumentException("Invalid available quantity.");
        }
        return this.bookRepository.save(book);
    }

    @Transactional
    public Member addMember(Member member) {
        if (member.getName() == null || member.getName().isBlank()) {
            throw new IllegalArgumentException("Member name is required.");
        }
        return this.memberRepository.save(member);
    }

    @Transactional
    public Issue issueBook(Issue issue) {
        if (issue.getMemberId() == null) {
            throw new IllegalArgumentException("Member ID is required.");
        }
        this.memberRepository.findById(issue.getMemberId())
                .orElseThrow(() -> new IllegalArgumentException("Member not found. Enter a valid Member ID."));

        if (issue.getBookId() == null) {
            throw new IllegalArgumentException("Book ID is required.");
        }
        Book book = this.bookRepository.findById(issue.getBookId())
                .orElseThrow(() -> new IllegalArgumentException("Book not found. Enter a valid Book ID."));

        if (issue.getIssueDate() == null) {
            throw new IllegalArgumentException("Please select an issue date.");
        }
        if (book.getAvailable() == null || book.getAvailable() <= 0) {
            throw new IllegalStateException("This book is currently unavailable.");
        }

        book.setAvailable(book.getAvailable() - 1);
        this.bookRepository.save(book);
        return this.issueRepository.save(issue);
    }

    @Transactional
    public void returnBook(Integer issueId) {
        Issue issue = this.issueRepository.findById(issueId)
                .orElseThrow(() -> new IllegalArgumentException("Issue record not found."));
        Book book = this.bookRepository.findById(issue.getBookId())
                .orElseThrow(() -> new IllegalArgumentException("Book not found."));

        if (book.getQuantity() == null) {
            throw new IllegalStateException("Book quantity is not configured.");
        }
        int available = book.getAvailable() == null ? 0 : book.getAvailable();
        if (available >= book.getQuantity()) {
            throw new IllegalStateException("Available quantity is already full.");
        }

        book.setAvailable(available + 1);
        this.bookRepository.save(book);
        this.issueRepository.delete(issue);
    }

    public List<Book> searchBooksByTitle(String title) {
        if (title != null && !title.isBlank()) {
            return this.bookRepository.findAll().stream()
                    .filter(book -> book.getTitle() != null && book.getTitle().toLowerCase().contains(title.toLowerCase()))
                    .toList();
        }
        return this.bookRepository.findAll();
    }
}