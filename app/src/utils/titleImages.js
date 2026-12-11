
const titleImages = {
    'Breaking Bad': 'breaking-bad.jpg',
};

export function getTitleImage(title) {
    const filename = titleImages[title.name];

    return filename
        ? `/images/titles/${filename}`
        : null;
}

export function getTitleBackground(title) {
    if (title.name === 'Breaking Bad') {
        return '/images/backgrounds/breaking-bad.jpg';
    }

    return getTitleImage(title);
}
