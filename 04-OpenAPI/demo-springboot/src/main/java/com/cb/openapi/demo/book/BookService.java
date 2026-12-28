package com.cb.openapi.demo.book;

import com.cb.openapi.demo.book.dto.CreateBookRequest;
import com.cb.openapi.demo.book.dto.UpdateBookRequest;
import com.cb.openapi.demo.book.model.Book;
import com.cb.openapi.demo.book.model.BookStatus;
import com.cb.openapi.demo.common.BusinessException;
import com.cb.openapi.demo.common.ErrorCode;
import com.cb.openapi.demo.common.PageResult;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 内存版图书服务，仅用于 Demo（无数据库依赖，启动即可运行）。
 */
@Service
public class BookService {

    private final Map<Long, Book> store = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(0);

    public BookService() {
        save(new Book(null, "深入理解 Java 虚拟机", "周志明",
                new java.math.BigDecimal("89.00"), BookStatus.ON_SHELF, LocalDateTime.now()));
        save(new Book(null, "Spring 微服务最佳实践", "示例作者",
                new java.math.BigDecimal("79.50"), BookStatus.ON_SHELF, LocalDateTime.now()));
    }

    public PageResult<Book> page(int page, int size, String keyword) {
        String kw = keyword == null ? "" : keyword.trim().toLowerCase();

        List<Book> filtered = store.values().stream()
                .filter(b -> kw.isEmpty()
                        || b.title().toLowerCase().contains(kw)
                        || b.author().toLowerCase().contains(kw))
                .sorted(Comparator.comparing(Book::id))
                .toList();

        int total = filtered.size();
        int fromIndex = Math.min((page - 1) * size, total);
        int toIndex = Math.min(fromIndex + size, total);
        List<Book> records = filtered.subList(fromIndex, toIndex);

        return PageResult.of(records, total, page, size);
    }

    public Book getById(Long id) {
        Book book = store.get(id);
        if (book == null) {
            throw new BusinessException(ErrorCode.BOOK_NOT_FOUND, "图书不存在：id=" + id);
        }
        return book;
    }

    public Book create(CreateBookRequest request) {
        String title = request.title().trim();
        ensureTitleNotDuplicated(title, null);

        Book book = new Book(
                null,
                title,
                request.author().trim(),
                request.price(),
                request.status() == null ? BookStatus.ON_SHELF : request.status(),
                LocalDateTime.now());
        return save(book);
    }

    public Book update(Long id, UpdateBookRequest request) {
        Book existing = getById(id);
        String title = request.title().trim();
        ensureTitleNotDuplicated(title, id);

        Book updated = new Book(id, title, request.author().trim(),
                request.price(), request.status(), existing.createdAt());
        store.put(id, updated);
        return updated;
    }

    public void delete(Long id) {
        if (store.remove(id) == null) {
            throw new BusinessException(ErrorCode.BOOK_NOT_FOUND, "图书不存在：id=" + id);
        }
    }

    private Book save(Book book) {
        long id = idGenerator.incrementAndGet();
        Book withId = new Book(id, book.title(), book.author(), book.price(),
                book.status(), book.createdAt());
        store.put(id, withId);
        return withId;
    }

    private void ensureTitleNotDuplicated(String title, Long excludeId) {
        boolean duplicated = store.values().stream()
                .anyMatch(b -> b.title().equalsIgnoreCase(title)
                        && (excludeId == null || !b.id().equals(excludeId)));
        if (duplicated) {
            throw new BusinessException(ErrorCode.BOOK_TITLE_DUPLICATED, "同名图书已存在：" + title);
        }
    }
}
