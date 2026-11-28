package com.umc.movie.service;

import com.umc.movie.dto.CreateFavoriteRequest;
import com.umc.movie.entity.Favorite;
import com.umc.movie.entity.Member;
import com.umc.movie.exception.ApiException;
import com.umc.movie.repository.FavoriteRepository;
import com.umc.movie.repository.MemberRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FavoriteServiceTest {
    @Mock FavoriteRepository favorites;
    @Mock MemberRepository members;
    @InjectMocks FavoriteService service;

    @Test void savesFavoriteWhenNotAlreadySaved() {
        Member member = mock(Member.class);
        when(members.findById(1L)).thenReturn(Optional.of(member));
        when(favorites.existsByMember_MemberIdAndMovieId(1L, 550L)).thenReturn(false);
        when(favorites.save(any(Favorite.class))).thenAnswer(inv -> inv.getArgument(0));
        assertEquals(550L, service.create(1L, new CreateFavoriteRequest(550L)).movieId());
        verify(favorites).save(any(Favorite.class));
    }

    @Test void rejectsDuplicateFavoriteWithConflictCode() {
        when(members.findById(1L)).thenReturn(Optional.of(mock(Member.class)));
        when(favorites.existsByMember_MemberIdAndMovieId(1L, 550L)).thenReturn(true);
        ApiException error = assertThrows(ApiException.class, () -> service.create(1L, new CreateFavoriteRequest(550L)));
        assertEquals("FAVORITE409_1", error.getCode());
        verify(favorites, never()).save(any());
    }
}
