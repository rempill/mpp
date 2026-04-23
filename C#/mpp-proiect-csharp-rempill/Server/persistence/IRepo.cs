using Shared.domain;

namespace Server.persistence;

public interface IRepo<TE, TId> where TE : Entity<TId>
{
    List<TE> FindAll();
    TE FindById(TId id);
    bool Save(TE item);
    TE Delete(TId id);
    bool Update(TE item);
}