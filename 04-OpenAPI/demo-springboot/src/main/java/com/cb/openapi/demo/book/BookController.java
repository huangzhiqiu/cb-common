package com.cb.openapi.demo.book;

import com.cb.openapi.demo.book.dto.CreateBookRequest;
import com.cb.openapi.demo.book.dto.UpdateBookRequest;
import com.cb.openapi.demo.book.model.Book;
import com.cb.openapi.demo.common.ApiError;
import com.cb.openapi.demo.common.PageResult;
import com.cb.openapi.demo.common.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "图书管理", description = "图书的分页查询、创建、更新与删除")
@SecurityRequirement(name = "bearerAuth")
@Validated
@RestController
@RequestMapping("/api/v1/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @Operation(summary = "分页查询图书", description = "支持按书名/作者关键字模糊搜索，页码从 1 开始。")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "查询成功"),
            @ApiResponse(responseCode = "400", description = "分页参数非法",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @GetMapping
    public R<PageResult<Book>> page(
            @Parameter(description = "页码，从 1 开始", example = "1")
            @RequestParam(defaultValue = "1") @Min(value = 1, message = "page 必须 >= 1") int page,

            @Parameter(description = "每页条数，最大 100", example = "20")
            @RequestParam(defaultValue = "20") @Min(value = 1, message = "size 必须 >= 1")
            @Max(value = 100, message = "size 最大为 100") int size,

            @Parameter(description = "书名或作者关键字")
            @RequestParam(required = false) String keyword) {

        return R.ok(bookService.page(page, size, keyword));
    }

    @Operation(summary = "根据 ID 查询图书")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "查询成功"),
            @ApiResponse(responseCode = "404", description = "图书不存在",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @GetMapping("/{id}")
    public R<Book> getById(
            @Parameter(description = "图书 ID", required = true, example = "1")
            @PathVariable Long id) {
        return R.ok(bookService.getById(id));
    }

    @Operation(summary = "创建图书")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "创建成功"),
            @ApiResponse(responseCode = "400", description = "参数校验失败",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "同名图书冲突",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @PostMapping
    public ResponseEntity<R<Book>> create(@Valid @RequestBody CreateBookRequest request) {
        Book created = bookService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(R.ok(created));
    }

    @Operation(summary = "全量更新图书")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "更新成功"),
            @ApiResponse(responseCode = "400", description = "参数校验失败",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "图书不存在",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "同名图书冲突",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @PutMapping("/{id}")
    public R<Book> update(
            @Parameter(description = "图书 ID", required = true) @PathVariable Long id,
            @Valid @RequestBody UpdateBookRequest request) {
        return R.ok(bookService.update(id, request));
    }

    @Operation(summary = "删除图书", description = "删除成功返回 204；重复删除不存在的 ID 返回 404。")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "删除成功，无响应体"),
            @ApiResponse(responseCode = "404", description = "图书不存在",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "图书 ID", required = true) @PathVariable Long id) {
        bookService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
