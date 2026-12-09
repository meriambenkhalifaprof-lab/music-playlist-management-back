package com.backend.playlistApp.application.playList.export;

import com.backend.playlistApp.application.playList.export.dto.PlayListExportResult;
import com.backend.playlistApp.domain.playlist.PlayListId;
public interface ExportPlayList {
    PlayListExportResult executer(PlayListId id);

}
