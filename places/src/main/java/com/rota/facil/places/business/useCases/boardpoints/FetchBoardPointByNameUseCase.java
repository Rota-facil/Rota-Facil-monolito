package com.rota.facil.places.business.useCases.boardpoints;

import com.rota.facil.annotations.UseCase;
import com.rota.facil.places.business.helpers.boardpoints.FindBoardPointByNameHelper;
import com.rota.facil.places.http.dto.response.boardpoints.BoardPointResponse;
import com.rota.facil.places.persistence.mappers.BoardPointMapper;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;

@UseCase
@RequiredArgsConstructor
public class FetchBoardPointByNameUseCase {
    private final FindBoardPointByNameHelper findBoardPointByNameHelper;
    private final BoardPointMapper boardPointMapper;

    public BoardPointResponse execute(String name, UserEntity currentUser) {
        return boardPointMapper.mapToResponse(
                findBoardPointByNameHelper.execute(name, currentUser.getPrefecture().getId())
        );
    }
}
