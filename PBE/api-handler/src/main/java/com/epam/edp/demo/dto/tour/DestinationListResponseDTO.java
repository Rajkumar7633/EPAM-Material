package com.epam.edp.demo.dto.tour;

import java.util.ArrayList;
import java.util.List;

public class DestinationListResponseDTO {
    private List<String> destinations;

    public DestinationListResponseDTO(List<String> destinations) { this.destinations = destinations == null ? null : new ArrayList<>(destinations); }
    public List<String> getDestinations() { return destinations == null ? null : new ArrayList<>(destinations); }
    public void setDestinations(List<String> destinations) { this.destinations = destinations == null ? null : new ArrayList<>(destinations); }
}
