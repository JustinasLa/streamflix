
import api from './api';

const titleService = {
    async getAllTitles() {
        const response = await api.get('/titles');
        return response.data.titles;
    },

    async getTitle(id) {
        const response = await api.get(`/titles/${id}`);
        return response.data;
    },

    async getGenres(titleId) {
        const response = await api.get(
            `/titles/${titleId}/genres`
        );
        return response.data.genres;
    },

    async getQualities(titleId) {
        const response = await api.get(
            `/titles/${titleId}/qualities`
        );
        return response.data.qualities;
    },

    async getViewingGuidelines(titleId) {
        const response = await api.get(
            `/titles/${titleId}/viewing-guidelines`
        );
        return response.data.viewingGuidelines;
    },

    async getSeasons(titleId) {
        const response = await api.get(
            `/titles/${titleId}/seasons`
        );
        return response.data.seasons;
    },

    async getEpisodes(seasonId) {
        const response = await api.get(
            `/seasons/${seasonId}/episodes`
        );
        return response.data.episodes;
    },
};

export default titleService;
