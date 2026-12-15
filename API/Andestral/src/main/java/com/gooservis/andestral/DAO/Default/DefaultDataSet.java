package com.gooservis.andestral.DAO.Default;

import com.gooservis.andestral.Models.Default;
import com.gooservis.andestral.Parameters.Default.DefaultParameters.Add;
import com.gooservis.andestral.Parameters.Default.DefaultParameters.Update;
import com.gooservis.andestral.Parameters.Response.PaginationResponse;
import java.util.List;

public interface DefaultDataSet {
    Default create(Add parametro, String actor);
    Default update(Update parametro, String actor);
    Default findById(Long id);
    List<Default> findAll();
    PaginationResponse<Default> findAllPages(Integer page, Integer size);
    boolean delete(Long id, String actor);
}
