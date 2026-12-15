window.DefaultService = {
    create: function(parameter) {
        return ApiService.post("/default/add", parameter);
    },

    update: function(parameter) {
        return ApiService.put("/default/update", parameter);
    },

    list: function() {
        return ApiService.get("/default/getAll")
            .then(function(response) {
                return response && response.data ? response.data : [];
            });
    },

    getAllPages: function(page, size) {
        return ApiService.post("/default/getAllPages", {
            page: page || 1,
            size: size || 20
        }).then(function(response) {
            return response && response.data ? response.data : {
                page: page || 1,
                size: size || 20,
                totalRecords: 0,
                totalPages: 0,
                hasPrevious: false,
                hasNext: false,
                records: []
            };
        });
    },

    getById: function(defaultId) {
        return ApiService.post("/default/getById", {
            defaultId: defaultId
        });
    },

    delete: function(defaultId) {
        return ApiService.delete("/default/delete", {
            defaultId: defaultId
        });
    }
};
