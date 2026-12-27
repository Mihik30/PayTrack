package com.example.digital_wallet.dto;

import java.util.List;

public record SplitOverview(
        List<SplitResponse> created,
        List<OwedShareResponse> owed
) {
}
