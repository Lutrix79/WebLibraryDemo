package web.demo;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import web.demo.controllers.BooksController;
import web.demo.model.Book;
import web.demo.repositories.BookCoverRepository;
import web.demo.repositories.BookRepository;
import web.demo.services.BookCoverService;
import web.demo.services.BookService;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest
class DemoApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private BookRepository bookRepository;

	@MockitoBean
	private BookCoverRepository bookCoverRepository;

	@MockitoBean
	private BookService bookService;

	@MockitoBean
	private BookCoverService bookCoverService;

	@InjectMocks
	private BooksController booksController;

	@Test
	public void saveBookTest() throws Exception {
		final String name = "12213212";
		final String author = "asgdasaghr";
		final long id = 1;

		Book book = new Book();
		book.setId(id);
		book.setName(name);
		book.setAuthor(author);

		when(bookRepository.save(any(Book.class))).thenReturn(book);
		when(bookRepository.findById(any(Long.class))).thenReturn(Optional.of(book));

		mockMvc.perform(MockMvcRequestBuilders
						.post("/books")
						.content(asJsonString(book))
						.contentType(MediaType.APPLICATION_JSON)
						.accept(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(id))
				.andExpect(jsonPath("$.name").value(name))
				.andExpect(jsonPath("$.author").value(author));

		mockMvc.perform(MockMvcRequestBuilders
						.get("/books/" + id)
						.accept(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(id))
				.andExpect(jsonPath("$.name").value(name))
				.andExpect(jsonPath("$.author").value(author));
	}

	private String asJsonString(final Object obj) {
		try {
			return new ObjectMapper().writeValueAsString(obj);
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}
}