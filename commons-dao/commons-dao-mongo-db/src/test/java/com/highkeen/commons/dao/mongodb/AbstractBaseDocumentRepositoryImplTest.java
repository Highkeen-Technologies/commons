package com.highkeen.commons.dao.mongodb;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.mongodb.core.MongoTemplate;

import com.highkeen.commons.dao.mongodb.domain.AbstractBaseDocument;

class AbstractBaseDocumentRepositoryImplTest {

	static class Member extends AbstractBaseDocument<String> {
		String id;

		Member(String id) {
			this.id = id;
		}

		@Override
		public String getKey() {
			return id;
		}
	}

	static class MemberRepository extends AbstractBaseDocumentRepositoryImpl<Member, String> {
	}

	MongoTemplate template = mock(MongoTemplate.class);
	MemberRepository repository = new MemberRepository();

	@BeforeEach
	void wire() {
		repository.mongoTemplate = template;
	}

	@Test
	void resolvesDocumentClassFromGenericType() {
		assertThat(repository.PERSISTENT_CLASS).isEqualTo(Member.class);
	}

	@Test
	void findByIdWrapsResult() {
		Member asha = new Member("m-1");
		when(template.findById("m-1", Member.class)).thenReturn(asha);

		assertThat(repository.findById("m-1")).contains(asha);
		assertThat(repository.findById("missing")).isEmpty();
	}

	@Test
	void saveDelegatesToTemplate() {
		Member asha = new Member("m-1");
		when(template.save(asha)).thenReturn(asha);

		assertThat(repository.save(asha)).isSameAs(asha);
	}

	@Test
	void documentsWithTheSameKeyAreEqual() {
		assertThat(new Member("m-1")).isEqualTo(new Member("m-1")).hasSameHashCodeAs(new Member("m-1"));
		assertThat(new Member("m-1")).isNotEqualTo(new Member("m-2"));
		assertThat(new Member("m-1").getActive()).isTrue();
	}
}
